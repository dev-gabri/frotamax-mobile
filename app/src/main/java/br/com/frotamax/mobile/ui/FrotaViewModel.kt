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

data class Sessao(val usuario: Usuario? = null, val veiculo: Veiculo? = null, val carregando: Boolean = false, val selecionando: Boolean = false, val selecaoConcluida: Boolean = false, val erro: String? = null)
class FrotaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as FrotaApplication).repository
    private val autenticacao: Autenticacao = repository
    private val mutable = MutableStateFlow(Sessao())
    val sessao = mutable.asStateFlow()
    val veiculos = repository.veiculos
    fun entrar(identifier: String) {
        if (mutable.value.carregando) return
        val erro = Validacoes.identificador(identifier)
        if (erro != null) { mutable.update { it.copy(erro = erro) }; return }
        viewModelScope.launch {
            mutable.update { it.copy(carregando = true, erro = null) }
            try {
                repository.prepararDemonstracao()
                val usuario = autenticacao.entrar(identifier)
                mutable.value = Sessao(usuario = usuario, erro = if (usuario == null) "Usuário não encontrado. Use motorista.demo nesta demonstração." else null)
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
    fun consumirSelecao() { mutable.update { it.copy(selecaoConcluida = false) } }
    fun sair() { mutable.value = Sessao() }
}
