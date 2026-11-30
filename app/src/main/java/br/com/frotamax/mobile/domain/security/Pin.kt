package br.com.frotamax.mobile.domain.security
import java.security.MessageDigest
/** Resumo do PIN local. Comparação em tempo constante para não revelar diferenças parciais. */
object Pin {
    fun resumo(sal: String, pin: String): String =
        MessageDigest.getInstance("SHA-256").digest("$sal:$pin".toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    fun confere(sal: String, hashEsperado: String, pin: String): Boolean =
        MessageDigest.isEqual(resumo(sal, pin).toByteArray(), hashEsperado.toByteArray())
}
