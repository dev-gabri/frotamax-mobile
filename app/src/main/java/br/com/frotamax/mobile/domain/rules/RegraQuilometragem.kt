package br.com.frotamax.mobile.domain.rules
/**
 * Regra de consistência da quilometragem (mesma regra do Frota Max Web):
 * a leitura não pode ser menor que a última conhecida do veículo.
 * Saltos acima de [SALTO_CONFIRMACAO] km exigem confirmação, para evitar erro de digitação.
 */
object RegraQuilometragem {
    const val SALTO_CONFIRMACAO = 1_000L
    sealed interface Resultado {
        data object Valida : Resultado
        data class ConfirmarSalto(val diferenca: Long) : Resultado
        data class Invalida(val mensagem: String) : Resultado
    }
    fun avaliar(nova: Long, referencia: Long): Resultado = when {
        nova < referencia -> Resultado.Invalida("A leitura não pode ser menor que a última registrada ($referencia km).")
        nova - referencia > SALTO_CONFIRMACAO -> Resultado.ConfirmarSalto(nova - referencia)
        else -> Resultado.Valida
    }
}
