package br.com.frotamax.mobile.ui.operacao
import android.app.Application
import androidx.lifecycle.*
import br.com.frotamax.mobile.FrotaApplication
import br.com.frotamax.mobile.data.local.entity.ItemChecklist
import br.com.frotamax.mobile.domain.rules.RegraChecklist
import br.com.frotamax.mobile.domain.rules.RegraQuilometragem
import br.com.frotamax.mobile.domain.validation.Validacoes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import android.net.Uri
import androidx.core.content.FileProvider
import br.com.frotamax.mobile.data.repository.RegistroHistorico
import br.com.frotamax.mobile.domain.rules.RegraOcorrencia
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Estado de uma operação de registro (quilometragem, checklist ou ocorrência). */
data class EstadoOperacao(
    val referenciaKm: Long? = null,
    val salvando: Boolean = false,
    val erro: String? = null,
    val confirmarSalto: Long? = null,
    val errosChecklist: Map<String, String> = emptyMap(),
    val erroTipo: String? = null,
    val erroDescricao: String? = null,
    val historico: List<RegistroHistorico>? = null,
    val arquivoExportado: Uri? = null,
    val concluida: String? = null
)

class OperacaoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as FrotaApplication).repository
    private val mutable = MutableStateFlow(EstadoOperacao())
    val estado = mutable.asStateFlow()
    /** Respostas em preenchimento; sobrevivem à rotação da tela. */
    val rascunhoChecklist = mutableMapOf<String, RegraChecklist.Resposta>()

    fun carregarReferencia(veiculoId: Long) = viewModelScope.launch {
        runCatching { repository.referenciaQuilometragem(veiculoId) }
            .onSuccess { km -> mutable.update { it.copy(referenciaKm = km) } }
            .onFailure { if (it is CancellationException) throw it; mutable.update { s -> s.copy(erro = "Não foi possível consultar a última quilometragem.") } }
    }

    fun registrarQuilometragem(usuarioId: Long?, veiculoId: Long?, texto: String, confirmado: Boolean = false) {
        if (mutable.value.salvando) return
        val erro = Validacoes.veiculo(veiculoId) ?: Validacoes.quilometragem(texto)
        if (erro != null || usuarioId == null || veiculoId == null) { mutable.update { it.copy(erro = erro ?: "Sessão encerrada. Entre novamente.") }; return }
        val km = texto.trim().toLong()
        salvar {
            val referencia = repository.referenciaQuilometragem(veiculoId)
            when (val r = RegraQuilometragem.avaliar(km, referencia)) {
                is RegraQuilometragem.Resultado.Invalida -> mutable.update { it.copy(salvando = false, erro = r.mensagem, referenciaKm = referencia) }
                is RegraQuilometragem.Resultado.ConfirmarSalto -> if (!confirmado) {
                    mutable.update { it.copy(salvando = false, confirmarSalto = r.diferenca) }
                } else gravarKm(usuarioId, veiculoId, km)
                RegraQuilometragem.Resultado.Valida -> gravarKm(usuarioId, veiculoId, km)
            }
        }
    }
    private suspend fun gravarKm(usuarioId: Long, veiculoId: Long, km: Long) {
        repository.registrarQuilometragem(usuarioId, veiculoId, km, System.currentTimeMillis())
        mutable.update { it.copy(salvando = false, referenciaKm = km, concluida = "Quilometragem registrada.") }
    }

    fun salvarChecklist(usuarioId: Long?, veiculoId: Long?, respostas: List<RegraChecklist.Resposta>, observacaoGeral: String) {
        if (mutable.value.salvando) return
        if (usuarioId == null || veiculoId == null) { mutable.update { it.copy(erro = Validacoes.veiculo(veiculoId) ?: "Sessão encerrada. Entre novamente.") }; return }
        val erros = RegraChecklist.validar(respostas)
        if (erros.isNotEmpty()) { mutable.update { it.copy(errosChecklist = erros, erro = "Revise os itens destacados (${erros.size}).") }; return }
        val itens = respostas.map { ItemChecklist(checklistId = 0, itemVerificado = it.item, condicao = it.condicao!!, observacao = it.observacao.trim()) }
        salvar {
            val situacao = RegraChecklist.situacao(respostas)
            repository.salvarChecklist(usuarioId, veiculoId, System.currentTimeMillis(), situacao, observacaoGeral.trim(), itens)
            mutable.update { it.copy(salvando = false, errosChecklist = emptyMap(), concluida = "Checklist salvo: $situacao.") }
        }
    }

    fun registrarOcorrencia(usuarioId: Long?, veiculoId: Long?, tipo: String?, descricao: String) {
        if (mutable.value.salvando) return
        if (usuarioId == null || veiculoId == null) { mutable.update { it.copy(erro = Validacoes.veiculo(veiculoId) ?: "Sessão encerrada. Entre novamente.") }; return }
        val erroTipo = RegraOcorrencia.validarTipo(tipo)
        val erroDescricao = RegraOcorrencia.validarDescricao(descricao)
        mutable.update { it.copy(erroTipo = erroTipo, erroDescricao = erroDescricao) }
        if (erroTipo != null || erroDescricao != null) return
        salvar {
            repository.registrarOcorrencia(usuarioId, veiculoId, tipo!!, descricao.trim(), System.currentTimeMillis())
            mutable.update { it.copy(salvando = false, concluida = "Ocorrência registrada.") }
        }
    }

    fun carregarHistorico(veiculoId: Long) = viewModelScope.launch {
        try { val lista = repository.historico(veiculoId); mutable.update { it.copy(historico = lista) } }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { mutable.update { it.copy(historico = emptyList(), erro = "Não foi possível carregar o histórico.") } }
    }

    /** Gera o CSV na pasta temporária do aplicativo e devolve um endereço content:// para compartilhamento. */
    fun exportar() {
        if (mutable.value.salvando) return
        salvar {
            val contexto = getApplication<Application>()
            val texto = repository.exportarCsv()
            val uri = withContext(Dispatchers.IO) {
                val pasta = File(contexto.cacheDir, "exportacoes").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
                val nome = "frotamax-registros-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT).format(Date()) + ".csv"
                val arquivo = File(pasta, nome).apply { writeText(texto, Charsets.UTF_8) }
                FileProvider.getUriForFile(contexto, contexto.packageName + ".arquivos", arquivo)
            }
            mutable.update { it.copy(salvando = false, arquivoExportado = uri) }
        }
    }
    /** Remove o aviso de um item assim que ele é respondido (o aviso não deve ficar depois de corrigido). */
    fun limparErroItem(item: String) { if (item in mutable.value.errosChecklist) mutable.update { it.copy(errosChecklist = it.errosChecklist - item) } }
    fun limparErroTipo() { if (mutable.value.erroTipo != null) mutable.update { it.copy(erroTipo = null) } }
    fun limparErroDescricao() { if (mutable.value.erroDescricao != null) mutable.update { it.copy(erroDescricao = null) } }
    fun limparErroKm() { if (mutable.value.erro != null) mutable.update { it.copy(erro = null) } }
    fun consumirExportacao() { mutable.update { it.copy(arquivoExportado = null) } }

    private fun salvar(bloco: suspend () -> Unit) {
        mutable.update { it.copy(salvando = true, erro = null, confirmarSalto = null) }
        viewModelScope.launch {
            try { bloco() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.update { it.copy(salvando = false, erro = "Não foi possível salvar no aparelho. Tente novamente.") } }
        }
    }
    fun consumirMensagens() { mutable.update { it.copy(erro = null, confirmarSalto = null, concluida = null) } }
}
