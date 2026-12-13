package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.AppsScriptUrlDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.LoginDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.PasswordDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.SettingsUiState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.SignInDialogState

/**
 * Tela configurada, sem login nem senha, tema escuro com valores ocultos, e com cada um
 * dos popups aberto (inclusive "Entrar", sem senha salva) (as Áreas e as Formas têm telas próprias).
 */
class SettingsUiStatePreviewParameterProvider : PreviewParameterProvider<SettingsUiState> {
    override val values: Sequence<SettingsUiState> = sequenceOf(
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            appsScriptUrl = "https://script.google.com/macros/s/AKfycbMinhaPlanilha/exec",
            isCustomAppsScriptUrl = true,
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
        ),
        SettingsUiState(themeMode = ThemeMode.SYSTEM, login = "", hasPassword = false),
        SettingsUiState(
            themeMode = ThemeMode.DARK,
            login = "alexandre",
            hasPassword = true,
            hideAmounts = true,
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            loginDialog = LoginDialogState(login = "alexandre"),
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            passwordDialog = PasswordDialogState(
                currentPassword = "errada",
                newPassword = "Nova@Senha1",
                confirmPassword = "Nova@Senha1",
                isCurrentPasswordWrong = true,
            ),
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = false,
            signInDialog = SignInDialogState(login = "alexandre"),
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            appsScriptUrl = "https://script.google.com/macros/s/AKfycbPadrao/exec",
            urlDialog = AppsScriptUrlDialogState(
                url = "https://script.google.com/macros/s/AKfycbPadrao/exec",
            ),
        ),
    )
}
