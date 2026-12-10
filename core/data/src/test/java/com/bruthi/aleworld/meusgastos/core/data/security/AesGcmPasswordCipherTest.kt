package com.bruthi.aleworld.meusgastos.core.data.security

import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** No teste, a chave é uma AES-256 comum da JVM (o Android Keystore não existe aqui). */
class AesGcmPasswordCipherTest {

    private val key = newKey()
    private val cipher = AesGcmPasswordCipher { key }

    @Test
    fun encrypt_thenDecrypt_returnsOriginalPassword() {
        val encrypted = cipher.encrypt("minha senha çé 123")

        assertEquals("minha senha çé 123", cipher.decrypt(encrypted))
    }

    @Test
    fun encrypt_doesNotContainPlainPassword_andIsMarkedAsEncrypted() {
        val encrypted = cipher.encrypt("segredo")

        assertFalse(encrypted.contains("segredo"))
        assertTrue(cipher.isEncrypted(encrypted))
    }

    @Test
    fun encrypt_samePasswordTwice_givesDifferentTexts() {
        assertNotEquals(cipher.encrypt("segredo"), cipher.encrypt("segredo"))
    }

    @Test
    fun isEncrypted_plainPasswordFromOldVersion_isFalse() {
        assertFalse(cipher.isEncrypted("segredo"))
    }

    @Test
    fun decrypt_withAnotherKey_returnsNull() {
        val encrypted = cipher.encrypt("segredo")
        val otherKey = newKey()

        assertNull(AesGcmPasswordCipher { otherKey }.decrypt(encrypted))
    }

    @Test
    fun decrypt_tamperedText_returnsNull() {
        val encrypted = cipher.encrypt("segredo")
        // Troca o primeiro caractere do texto cifrado (depois do segundo ":").
        val contentStart = encrypted.lastIndexOf(':') + 1
        val replacement = if (encrypted[contentStart] == 'A') 'B' else 'A'
        val tampered = encrypted.substring(0, contentStart) + replacement +
            encrypted.substring(contentStart + 1)

        assertNull(cipher.decrypt(tampered))
    }

    @Test
    fun decrypt_invalidFormat_returnsNull() {
        assertNull(cipher.decrypt("v1:não é base64"))
        assertNull(cipher.decrypt("segredo"))
    }

    private fun newKey(): SecretKey =
        KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
}
