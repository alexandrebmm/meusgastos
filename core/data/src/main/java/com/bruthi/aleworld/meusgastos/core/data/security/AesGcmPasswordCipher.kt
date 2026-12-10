package com.bruthi.aleworld.meusgastos.core.data.security

import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Cifra com AES-256-GCM. A chave vem de [keyProvider] (no app, do Android Keystore: ela
 * nunca sai do hardware/sistema e não vai junto com o banco). Formato gravado:
 * "v1:<IV em Base64>:<texto cifrado em Base64>". O IV é sorteado a cada cifragem (pelo
 * próprio Cipher), então a mesma senha nunca gera o mesmo texto. O GCM também confere a
 * integridade: um texto alterado ou cifrado com outra chave não é decifrado.
 */
class AesGcmPasswordCipher(
    private val keyProvider: () -> SecretKey,
) : PasswordCipher {

    override fun encrypt(password: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keyProvider())
        val encrypted = cipher.doFinal(password.toByteArray(StandardCharsets.UTF_8))
        return PREFIX + BASE64_ENCODER.encodeToString(cipher.iv) + SEPARATOR +
            BASE64_ENCODER.encodeToString(encrypted)
    }

    override fun decrypt(encrypted: String): String? {
        if (!isEncrypted(encrypted)) return null
        val parts = encrypted.removePrefix(PREFIX).split(SEPARATOR)
        if (parts.size != 2) return null
        return try {
            val iv = BASE64_DECODER.decode(parts[0])
            val content = BASE64_DECODER.decode(parts[1])
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, keyProvider(), GCMParameterSpec(TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(content), StandardCharsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IllegalArgumentException) {
            // Base64 inválido.
            null
        }
    }

    override fun isEncrypted(stored: String): Boolean = stored.startsWith(PREFIX)

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_LENGTH_BITS = 128
        const val PREFIX = "v1:"
        const val SEPARATOR = ":"
        val BASE64_ENCODER: Base64.Encoder = Base64.getEncoder()
        val BASE64_DECODER: Base64.Decoder = Base64.getDecoder()
    }
}
