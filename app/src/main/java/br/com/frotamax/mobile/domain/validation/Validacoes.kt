package br.com.frotamax.mobile.domain.validation
object Validacoes {
    fun identificador(value: String): String? = if (value.isBlank()) "Informe o identificador de acesso." else null
    fun pin(value: String): String? = if (Regex("\\d{4,6}").matches(value)) null else "Informe o PIN de 4 a 6 números."
    fun quilometragem(value: String): String? = if (value.trim().toLongOrNull()?.let { it in 0..LIMITE_KM } == true) null else "Informe uma quilometragem inteira válida, igual ou maior que zero."
    fun veiculo(id: Long?): String? = if (id != null && id > 0) null else "Selecione um veículo antes de continuar."
    fun obrigatorio(value: String): String? = if (value.isBlank()) "Preencha este campo obrigatório." else null
    const val LIMITE_KM = 5_000_000L
}
