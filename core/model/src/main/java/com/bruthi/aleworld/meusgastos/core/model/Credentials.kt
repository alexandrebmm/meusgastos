package com.bruthi.aleworld.meusgastos.core.model

/**
 * Login e senha usados para acessar a planilha (aba Configurações do Apps Script).
 * Strings vazias = ainda não configurado.
 */
data class Credentials(
    val login: String = "",
    val password: String = "",
) {
    /** true quando já existe uma senha salva no celular. */
    val hasPassword: Boolean get() = password.isNotEmpty()
}
