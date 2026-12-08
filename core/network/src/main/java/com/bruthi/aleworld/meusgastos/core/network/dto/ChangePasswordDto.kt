package com.bruthi.aleworld.meusgastos.core.network.dto

/** Código que o Apps Script devolve quando a senha enviada não bate com a célula B3. */
const val ERROR_CODE_UNAUTHORIZED = "UNAUTHORIZED"

/** POST que troca a senha da célula B3 da aba "Configurações". */
data class ChangePasswordRequest(
    /** Senha atual (a da célula B3). */
    val token: String,
    val newPassword: String,
    val action: String = "changePassword",
)

data class ChangePasswordResponse(
    val ok: Boolean,
    val error: String? = null,
    val code: String? = null,
)
