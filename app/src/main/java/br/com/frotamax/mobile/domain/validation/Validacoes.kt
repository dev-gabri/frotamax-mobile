package br.com.frotamax.mobile.domain.validation
object Validacoes {
    fun identificador(value: String): String? = if (value.isBlank()) "Informe o identificador de acesso." else null
    fun quilometragem(value: String): String? = if (value.trim().toLongOrNull()?.let { it >= 0 } == true) null else "Informe uma quilometragem inteira válida, igual ou maior que zero."
    fun veiculo(id: Long?): String? = if (id != null && id > 0) null else "Selecione um veículo antes de continuar."
    fun obrigatorio(value: String): String? = if (value.isBlank()) "Preencha este campo obrigatório." else null
}
