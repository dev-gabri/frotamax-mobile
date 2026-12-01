package br.com.frotamax.mobile.ui
import android.app.Application
import androidx.lifecycle.*
import br.com.frotamax.mobile.FrotaApplication
import br.com.frotamax.mobile.data.local.entity.*
import br.com.frotamax.mobile.domain.model.Autenticacao
import br.com.frotamax.mobile.domain.validation.Validacoes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** campoErro: "identificador" ou "pin" indica onde exibir o erro de validação. */
data class Sessao(val usuario: Usuario? = null, val campoErro: String? = null, val veiculo: Veiculo? = null, val carregando: Boolean = false, val selecionando: Boolean = false, val selecaoConcluida: Boolean = false, val erro: String? = null)
class FrotaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as FrotaApplication).repository
    private val autenticacao: Autenticacao = repository
    private val mutable = MutableStateFlow(Sessao())
    val sessao = mutable.asStateFlow()
    val veiculos = repository.veiculos
    private var falhas = 0
    private var bloqueadoAte = 0L
    /** Acesso local: identificador + PIN. Após 5 tentativas inválidas o acesso fica bloqueado por 30 segundos. */
    fun entrar(identifier: String, pin: String, agora: Long = System.currentTimeMillis()) {
        if (mutable.value.carregando) return
        if (agora < bloqueadoAte) {
            val segundos = (bloqueadoAte - agora + 999) / 1000
            mutable.update { it.copy(erro = "Muitas tentativas. Aguarde $segundos s e tente novamente.") }; return
        }
        Validacoes.identificador(identifier)?.let { e -> mutable.update { it.copy(erro = e, campoErro = "identificador") }; return }
        Validacoes.pin(pin)?.let { e -> mutable.update { it.copy(erro = e, campoErro = "pin") }; return }
        viewModelScope.launch {
            mutable.update { it.copy(carregando = true, erro = null) }
            try {
                repository.prepararDemonstracao()
                val usuario = autenticacao.entrar(identifier, pin)
                if (usuario == null) {
                    falhas++
                    if (falhas >= MAX_FALHAS) { bloqueadoAte = agora + BLOQUEIO_MS; falhas = 0 }
                    mutable.value = Sessao(erro = "Identificador ou PIN inválido, ou usuário inativo.", campoErro = "pin")
                } else {
                    falhas = 0
                    mutable.value = Sessao(usuario = usuario)
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = Sessao(erro = "Não foi possível abrir os dados locais. Tente novamente.") }
        }
    }
    fun selecionar(id: Long) {
        if (mutable.value.selecionando) return
        mutable.update { it.copy(selecionando = true, selecaoConcluida = false, erro = null) }
        viewModelScope.launch {
            try {
                val veiculo = repository.veiculo(id)
                mutable.update {
                    it.copy(
                        veiculo = veiculo,
                        selecionando = false,
                        selecaoConcluida = veiculo != null,
                        erro = if (veiculo == null) "Veículo não encontrado. Tente novamente." else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutable.update { it.copy(selecionando = false, erro = "Não foi possível selecionar o veículo. Tente novamente.") }
            }
        }
    }
    fun limparErroAcesso() { if (mutable.value.erro != null && mutable.value.usuario == null) mutable.update { it.copy(erro = null, campoErro = null) } }
    fun consumirSelecao() { mutable.update { it.copy(selecaoConcluida = false) } }
    /** Encerra a sessão: descarta usuário e veículo selecionado da memória. */
    fun sair() { mutable.value = Sessao() }
    companion object { const val MAX_FALHAS = 5; const val BLOQUEIO_MS = 30_000L }
}
