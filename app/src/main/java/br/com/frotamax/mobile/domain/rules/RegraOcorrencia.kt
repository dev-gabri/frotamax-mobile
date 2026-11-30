package br.com.frotamax.mobile.domain.rules
/** RF05 — ocorrências e irregularidades. Tipos iniciais, a confirmar com o Departamento de Frotas. */
object RegraOcorrencia {
    val TIPOS = listOf("Avaria", "Pane mecânica ou elétrica", "Acidente ou colisão", "Pneu", "Limpeza ou conservação", "Documentação", "Outros")
    const val MIN_DESCRICAO = 10
    const val MAX_DESCRICAO = 500
    fun validarTipo(tipo: String?): String? = if (tipo != null && tipo in TIPOS) null else "Escolha o tipo da ocorrência."
    fun validarDescricao(texto: String): String? = when {
        texto.trim().length < MIN_DESCRICAO -> "Descreva a ocorrência com pelo menos $MIN_DESCRICAO caracteres."
        texto.trim().length > MAX_DESCRICAO -> "Use no máximo $MAX_DESCRICAO caracteres."
        else -> null
    }
}
