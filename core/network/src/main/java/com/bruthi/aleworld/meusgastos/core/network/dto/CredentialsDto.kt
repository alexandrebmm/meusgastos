package com.bruthi.aleworld.meusgastos.core.network.dto

/** Código que o Apps Script devolve quando a senha enviada não bate com a célula B2. */
const val ERROR_CODE_UNAUTHORIZED = "UNAUTHORIZED"

/**
 * Código da configuração inicial quando a aba "Configurações" já existe na planilha. Vem com
 * `ok = true` quando o login e a senha enviados são os mesmos da planilha.
 */
const val ERROR_CODE_ALREADY_CONFIGURED = "ALREADY_CONFIGURED"

/**
 * POST da configuração inicial: cria a aba "Configurações" com login (A2) e senha (B2).
 * É a única requisição sem token.
 */
data class SetupCredentialsRequest(
    val login: String,
    val password: String,
    val action: String = "setupCredentials",
)

/**
 * POST que confere se [login] e [password] são os da aba "Configurações" (A2 e B2), para
 * entrar com credenciais que já estão na planilha. Também não leva token.
 */
data class SignInRequest(
    val login: String,
    val password: String,
    val action: String = "signIn",
)

/** POST que troca o login da célula A2. [token] é a senha da célula B2. */
data class ChangeLoginRequest(
    val token: String,
    val newLogin: String,
    val action: String = "changeLogin",
)

/** POST que só confere se [token] é a senha da célula B2. */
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
