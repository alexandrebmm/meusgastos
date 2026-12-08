package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.feature.settings.LoginDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.PasswordDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.SettingsUiState

/** Tela com login definido, sem login, tema escuro, e com cada um dos popups aberto. */
class SettingsUiStatePreviewParameterProvider : PreviewParameterProvider<SettingsUiState> {
    override val values: Sequence<SettingsUiState> = sequenceOf(
        SettingsUiState(themeMode = ThemeMode.LIGHT, login = "alexandre"),
        SettingsUiState(themeMode = ThemeMode.SYSTEM, login = ""),
        SettingsUiState(themeMode = ThemeMode.DARK, login = "alexandre"),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            loginDialog = LoginDialogState(login = "alexandre"),
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            passwordDialog = PasswordDialogState(
                currentPassword = "errada",
                newPassword = "Nova@Senha1",
                confirmPassword = "Nova@Senha1",
                isCurrentPasswordWrong = true,
            ),
        ),
    )
}
