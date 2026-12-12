package com.bruthi.aleworld.meusgastos.feature.settings.domain.model

/** Critérios de segurança que a nova senha precisa cumprir. */
enum class PasswordRequirement(val description: String) {
    MIN_LENGTH("no mínimo $MIN_PASSWORD_LENGTH caracteres"),
    UPPERCASE("uma letra maiúscula"),
    LOWERCASE("uma letra minúscula"),
    DIGIT("um número"),
    SPECIAL_CHARACTER("um caractere especial"),
}

const val MIN_PASSWORD_LENGTH = 8

/**
 * Critérios que [password] ainda não cumpre, na ordem de [PasswordRequirement].
 * Lista vazia = senha válida. Caractere especial é qualquer um que não seja letra,
 * número ou espaço (ex.: ! @ # $ % & * ? -).
 */
fun missingPasswordRequirements(password: String): List<PasswordRequirement> =
    PasswordRequirement.entries.filterNot { requirement ->
        when (requirement) {
            PasswordRequirement.MIN_LENGTH -> password.length >= MIN_PASSWORD_LENGTH
            PasswordRequirement.UPPERCASE -> password.any { it.isUpperCase() }
            PasswordRequirement.LOWERCASE -> password.any { it.isLowerCase() }
            PasswordRequirement.DIGIT -> password.any { it.isDigit() }
            PasswordRequirement.SPECIAL_CHARACTER ->
                password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
        }
    }
