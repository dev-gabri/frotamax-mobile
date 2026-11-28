package br.com.frotamax.mobile.security

import org.junit.Assert.*
import org.junit.Test

class PasswordHasherTest {
    @Test fun verifiesOnlyMatchingPassword() {
        val hasher = PasswordHasher()
        val password = CharArray(12) { ('a'.code + it).toChar() }
        val verifier = hasher.create(password)
        assertTrue(hasher.matches(password, verifier.salt, verifier.hash))
        assertFalse(hasher.matches(CharArray(12) { 'x' }, verifier.salt, verifier.hash))
    }
    @Test fun saltsAreRandom() {
        val hasher = PasswordHasher()
        val password = CharArray(12) { 'z' }
        val first = hasher.create(password)
        val second = hasher.create(password)
        assertFalse(first.salt.contentEquals(second.salt))
        assertFalse(first.hash.contentEquals(second.hash))
    }
}
