package br.com.frotamax.mobile.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Stores a random salt and derived verifier, never the password. */
class PasswordHasher {
    data class Verifier(val salt: ByteArray, val hash: ByteArray)
    fun create(password: CharArray): Verifier {
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        return Verifier(salt, derive(password, salt))
    }
    fun matches(password: CharArray, salt: ByteArray, hash: ByteArray): Boolean =
        MessageDigest.isEqual(derive(password, salt), hash)

    private fun derive(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, 600_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally { spec.clearPassword() }
    }
}
