package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.feature.settings.AddColoredItemDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.AppsScriptUrlDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.ColoredItemsDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.LoginDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.PasswordDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.SettingsUiState

/**
 * Tela configurada, sem login nem senha, tema escuro com valores ocultos, e com cada um
 * dos popups aberto (inclusive "Áreas", "Nova Área", "Formas" e "Nova Forma").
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
            passwordDialog = PasswordDialogState(requiresCurrentPassword = false),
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
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            categoriesDialog = ColoredItemsDialogState(),
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            categoriesDialog = ColoredItemsDialogState(),
            addCategoryDialog = AddColoredItemDialogState(
                name = "Pets",
                backgroundColor = 0xFF8E7CC3,
                hexText = "#8e7cc3",
            ),
        ),
        SettingsUiState(
            themeMode = ThemeMode.LIGHT,
            login = "alexandre",
            hasPassword = true,
            paymentMethods = DefaultPaymentMethods.all,
            paymentMethodsDialog = ColoredItemsDialogState(),
            addPaymentMethodDialog = AddColoredItemDialogState(
                name = "Wise",
                backgroundColor = 0xFF9FC5E8,
                hexText = "#9fc5e8",
                showsReimbursementOptions = true,
                acceptsReimbursement = true,
            ),
        ),
    )
}
