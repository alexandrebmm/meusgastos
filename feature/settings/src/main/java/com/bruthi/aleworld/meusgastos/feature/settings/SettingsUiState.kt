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
    /** true enquanto a troca está sendo enviada para a planilha. */
    val isSaving: Boolean = false,
    /** Falha ao falar com a planilha (ex.: sem internet); some ao editar qualquer campo. */
    val errorMessage: String? = null,
) {
    val missingRequirements: List<PasswordRequirement>
        get() = missingPasswordRequirements(newPassword)

    val confirmationMatches: Boolean get() = confirmPassword == newPassword

    /**
     * "Alterar" só fica ativo com tudo preenchido, senha forte, confirmação idêntica e
     * nenhuma troca em andamento.
     */
    val canConfirm: Boolean
        get() = currentPassword.isNotEmpty() &&
            newPassword.isNotEmpty() &&
            missingRequirements.isEmpty() &&
            confirmationMatches &&
            !isCurrentPasswordWrong &&
            !isSaving
}
