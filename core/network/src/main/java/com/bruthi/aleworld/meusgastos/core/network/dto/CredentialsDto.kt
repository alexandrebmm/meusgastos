package com.bruthi.aleworld.meusgastos.core.network.dto

/** Código que o Apps Script devolve quando a senha enviada não bate com a célula B3. */
const val ERROR_CODE_UNAUTHORIZED = "UNAUTHORIZED"

/** Código da configuração inicial quando a aba "Configurações" já existe na planilha. */
const val ERROR_CODE_ALREADY_CONFIGURED = "ALREADY_CONFIGURED"

/**
 * POST da configuração inicial: cria a aba "Configurações" com login (B2) e senha (B3).
 * É a única requisição sem token.
 */
data class SetupCredentialsRequest(
    val login: String,
    val password: String,
    val action: String = "setupCredentials",
)

/** POST que troca o login da célula B2. [token] é a senha da célula B3. */
data class ChangeLoginRequest(
    val token: String,
    val newLogin: String,
    val action: String = "changeLogin",
)

/** POST que só confere se [token] é a senha da célula B3. */
data class VerifyPasswordRequest(
    val token: String,
    val action: String = "verifyPassword",
)

/** Resposta das ações de credenciais (configurar, conferir, trocar login e senha). */
data class CredentialsActionResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED], [ERROR_CODE_ALREADY_CONFIGURED] ou null. */
    val code: String? = null,
)
