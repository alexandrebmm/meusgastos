package com.bruthi.aleworld.meusgastos.core.data.security

/** Cifra a senha da planilha antes de ela ir para o Room. */
interface PasswordCipher {

    /** Texto cifrado, no formato que [decrypt] entende. */
    fun encrypt(password: String): String

    /** A senha, ou null se o texto não puder ser decifrado (ex.: a chave foi perdida). */
    fun decrypt(encrypted: String): String?

    /**
     * true se [stored] já está cifrado. Uma senha salva por uma versão anterior do app
     * está em texto puro e dá false.
     */
    fun isEncrypted(stored: String): Boolean
}
