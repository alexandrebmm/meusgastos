package com.bruthi.aleworld.meusgastos.core.model

/** Login e senha usados para acessar a planilha (aba Configurações do Apps Script). */
data class Credentials(
    val login: String,
    val password: String,
)
