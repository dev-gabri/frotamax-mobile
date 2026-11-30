package br.com.frotamax.mobile.domain.export
import br.com.frotamax.mobile.data.local.entity.*
import java.text.SimpleDateFormat
import java.util.*
/**
 * Gera o CSV que o Departamento de Frotas recebe por compartilhamento (e-mail, Drive, WhatsApp etc.).
 * Separador ";" e BOM UTF-8 para abrir corretamente no Excel em português. Não inclui PIN nem dados de acesso.
 */
object ExportadorCsv {
    /** Marca de ordem de bytes UTF-8: faz o Excel reconhecer acentos. */
    val BOM = Char(0xFEFF).toString()
    val CABECALHO = listOf("registro", "data_hora", "placa", "veiculo", "usuario", "quilometragem", "situacao_ou_tipo", "item", "condicao", "descricao_ou_observacao")
    fun gerar(
        usuarios: List<Usuario>, veiculos: List<Veiculo>, km: List<RegistroQuilometragem>,
        checklists: List<Checklist>, itens: List<ItemChecklist>, ocorrencias: List<Ocorrencia>,
        fuso: TimeZone = TimeZone.getDefault()
    ): String {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).apply { timeZone = fuso }
        val nome = usuarios.associate { it.id to it.nome }
        val carro = veiculos.associateBy { it.id }
        val linhas = mutableListOf<Pair<Long, List<String>>>()
        fun base(tipo: String, data: Long, veiculoId: Long, usuarioId: Long) =
            listOf(tipo, formato.format(Date(data)), carro[veiculoId]?.placa.orEmpty(), carro[veiculoId]?.modelo.orEmpty(), nome[usuarioId].orEmpty())
        km.forEach { linhas += it.dataHora to base("Quilometragem", it.dataHora, it.veiculoId, it.usuarioId) + listOf(it.quilometragem.toString(), "", "", "", "") }
        val itensPor = itens.groupBy { it.checklistId }
        checklists.forEach { c ->
            linhas += c.dataHora to base("Checklist", c.dataHora, c.veiculoId, c.usuarioId) + listOf("", c.situacao, "", "", c.observacaoGeral)
            itensPor[c.id].orEmpty().forEach { i ->
                linhas += c.dataHora to base("Item de checklist", c.dataHora, c.veiculoId, c.usuarioId) + listOf("", c.situacao, i.itemVerificado, i.condicao, i.observacao)
            }
        }
        ocorrencias.forEach { linhas += it.dataHora to base("Ocorrência", it.dataHora, it.veiculoId, it.usuarioId) + listOf("", it.tipo, "", "", it.descricao) }
        val corpo = linhas.sortedBy { it.first }.joinToString("\r\n") { (_, campos) -> campos.joinToString(";") { campo(it) } }
        return BOM + CABECALHO.joinToString(";") + "\r\n" + corpo + if (corpo.isEmpty()) "" else "\r\n"
    }
    /** Aspas quando necessário e neutralização de fórmulas (=, +, -, @) para não executar nada no Excel. */
    fun campo(valor: String): String {
        val seguro = if (valor.isNotEmpty() && valor[0] in "=+-@" && valor.toLongOrNull() == null) "'$valor" else valor
        return if (seguro.any { it == ';' || it == '"' || it == '\n' || it == '\r' }) "\"" + seguro.replace("\"", "\"\"") + "\"" else seguro
    }
}
