package com.bruthi.aleworld.meusgastos.core.network.dto

/** POST que troca a senha da célula B2 da aba "Configurações". */
data class ChangePasswordRequest(
    /** Senha atual (a da célula B2). */
    val token: String,
    val newPassword: String,
    val action: String = "changePassword",
)
