package br.com.frotamax.mobile.domain.rules
/**
 * Itens do checklist (versão inicial, a confirmar com o Departamento de Frotas).
 * Todos os itens são obrigatórios; "Atenção" ou "Problema" exigem observação.
 */
object RegraChecklist {
    const val OK = "OK"
    const val ATENCAO = "Atenção"
    const val PROBLEMA = "Problema"
    const val SEM_PENDENCIAS = "Sem pendências"
    const val COM_PENDENCIAS = "Com pendências"
    val ITENS = listOf(
        "Pneus e estepe",
        "Iluminação e sinalização",
        "Freios",
        "Níveis de óleo e água",
        "Lataria, vidros e retrovisores",
        "Limpeza interna e externa",
        "Documentos do veículo",
        "Equipamentos obrigatórios (triângulo, macaco, chave de roda)"
    )
    data class Resposta(val item: String, val condicao: String?, val observacao: String)
    /** Retorna mapa item → mensagem de erro. Vazio quando o checklist pode ser salvo. */
    fun validar(respostas: List<Resposta>): Map<String, String> = respostas.mapNotNull { r ->
        when {
            r.condicao == null -> r.item to "Escolha a condição deste item."
            r.condicao != OK && r.observacao.isBlank() -> r.item to "Descreva o que foi observado."
            else -> null
        }
    }.toMap()
    fun situacao(respostas: List<Resposta>): String = if (respostas.all { it.condicao == OK }) SEM_PENDENCIAS else COM_PENDENCIAS
}
