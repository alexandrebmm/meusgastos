package com.bruthi.aleworld.meusgastos.feature.settings

import com.bruthi.aleworld.meusgastos.core.model.ThemeMode

/**
 * Estado da tela "Configurações". [loginDialog] e [passwordDialog] são null enquanto o
 * respectivo popup estiver fechado.
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val login: String = "",
    val loginDialog: LoginDialogState? = null,
    val passwordDialog: PasswordDialogState? = null,
)

/** Popup "Alterar Login". */
data class LoginDialogState(
    val login: String = "",
) {
    val canConfirm: Boolean get() = login.isNotBlank()
}

/** Popup "Alterar Senha". */
data class PasswordDialogState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    /** true depois de tentar alterar com a senha atual errada; volta a false ao editá-la. */
    val isCurrentPasswordWrong: Boolean = false,
) {
    val missingRequirements: List<PasswordRequirement>
        get() = missingPasswordRequirements(newPassword)

    val confirmationMatches: Boolean get() = confirmPassword == newPassword

    /** "Alterar" só fica ativo com tudo preenchido, senha forte e confirmação idêntica. */
    val canConfirm: Boolean
        get() = currentPassword.isNotEmpty() &&
            newPassword.isNotEmpty() &&
            missingRequirements.isEmpty() &&
            confirmationMatches &&
            !isCurrentPasswordWrong
}
