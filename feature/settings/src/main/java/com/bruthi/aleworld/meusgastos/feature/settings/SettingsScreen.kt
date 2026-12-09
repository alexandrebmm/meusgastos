package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledDropdown
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.HideAmountsPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.SettingsUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ThemeModePreviewParameterProvider

/** Tela "Configurações": tema do app, login, senha, URL do Apps Script e "Exibir valores". */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        uiState = uiState,
        onThemeModeChanged = viewModel::onThemeModeChanged,
        onHideAmountsChanged = viewModel::onHideAmountsChanged,
        onEditUrlClick = viewModel::onEditUrlClick,
        onUrlDialogValueChange = viewModel::onUrlDialogValueChange,
        onUrlDialogDismiss = viewModel::onUrlDialogDismiss,
        onUrlDialogConfirm = viewModel::onUrlDialogConfirm,
        onUrlDialogRestoreDefault = viewModel::onUrlDialogRestoreDefault,
        onEditLoginClick = viewModel::onEditLoginClick,
        onLoginDialogValueChange = viewModel::onLoginDialogValueChange,
        onLoginDialogDismiss = viewModel::onLoginDialogDismiss,
        onLoginDialogConfirm = viewModel::onLoginDialogConfirm,
        onEditPasswordClick = viewModel::onEditPasswordClick,
        onCurrentPasswordChange = viewModel::onCurrentPasswordChange,
        onNewPasswordChange = viewModel::onNewPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onPasswordDialogDismiss = viewModel::onPasswordDialogDismiss,
        onPasswordDialogConfirm = viewModel::onPasswordDialogConfirm,
        categoryActions = viewModel.categoryActions,
        paymentMethodActions = viewModel.paymentMethodActions,
        modifier = modifier,
    )
}

/**
 * Conteúdo da tela, sem ViewModel. Novas configurações entram aqui, uma abaixo da outra.
 * Os popups de login e senha aparecem quando o respectivo estado em [uiState] não é null.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
    uiState: SettingsUiState,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onHideAmountsChanged: (Boolean) -> Unit,
    onEditUrlClick: () -> Unit,
    onUrlDialogValueChange: (String) -> Unit,
    onUrlDialogDismiss: () -> Unit,
    onUrlDialogConfirm: () -> Unit,
    onUrlDialogRestoreDefault: () -> Unit,
    onEditLoginClick: () -> Unit,
    onLoginDialogValueChange: (String) -> Unit,
    onLoginDialogDismiss: () -> Unit,
    onLoginDialogConfirm: () -> Unit,
    onEditPasswordClick: () -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onPasswordDialogDismiss: () -> Unit,
    onPasswordDialogConfirm: () -> Unit,
    categoryActions: ColoredListActions,
    paymentMethodActions: ColoredListActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Configurações") }) },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
        ) {
            ThemeModeSetting(
                selected = uiState.themeMode,
                onSelected = onThemeModeChanged,
            )
            CredentialSetting(
                label = "Login",
                value = uiState.login.ifBlank { LOGIN_NOT_DEFINED },
                onEditClick = onEditLoginClick,
            )
            CredentialSetting(
                label = "Senha",
                value = if (uiState.hasPassword) MASKED_PASSWORD else PASSWORD_NOT_DEFINED,
                onEditClick = onEditPasswordClick,
            )
            CredentialSetting(
                label = "URL do Apps Script",
                value = uiState.appsScriptUrl.ifBlank { URL_NOT_DEFINED },
                onEditClick = onEditUrlClick,
            )
            CredentialSetting(
                label = "Áreas",
                value = itemsSummary(uiState.categories.size, "área", "áreas"),
                onEditClick = categoryActions.onEditClick,
            )
            CredentialSetting(
                label = "Formas",
                value = itemsSummary(uiState.paymentMethods.size, "forma", "formas"),
                onEditClick = paymentMethodActions.onEditClick,
            )
            HorizontalDivider()
            ShowAmountsSetting(
                showAmounts = !uiState.hideAmounts,
                onShowAmountsChange = { show -> onHideAmountsChanged(!show) },
            )
        }
    }

    uiState.loginDialog?.let { state ->
        ChangeLoginDialog(
            state = state,
            onLoginChange = onLoginDialogValueChange,
            onDismiss = onLoginDialogDismiss,
            onConfirm = onLoginDialogConfirm,
        )
    }

    uiState.urlDialog?.let { state ->
        ChangeAppsScriptUrlDialog(
            state = state,
            onUrlChange = onUrlDialogValueChange,
            onDismiss = onUrlDialogDismiss,
            onConfirm = onUrlDialogConfirm,
            onRestoreDefault = onUrlDialogRestoreDefault,
        )
    }

    uiState.categoriesDialog?.let { state ->
        ColoredItemsDialog(
            title = "Áreas",
            description = "Ficam na aba Configurações da planilha. Áreas usadas em gastos " +
                "não podem ser removidas.",
            addLabel = "Nova Área",
            state = state,
            items = uiState.categories.map { it.toColoredItem() },
            onAddClick = categoryActions.onAddClick,
            onRemove = categoryActions.onRemove,
            onDismiss = categoryActions.onDismiss,
        )
    }

    // Depois do popup "Áreas", para ficar por cima dele.
    uiState.addCategoryDialog?.let { state ->
        AddColoredItemDialog(
            title = "Nova Área",
            state = state,
            onNameChange = categoryActions.onAddNameChange,
            onColorSelect = categoryActions.onAddColorSelect,
            onHexChange = categoryActions.onAddHexChange,
            onContentColorSelect = categoryActions.onAddContentColorSelect,
            onAcceptsReimbursementChange = categoryActions.onAddAcceptsReimbursementChange,
            onHidesReimbursementChange = categoryActions.onAddHidesReimbursementChange,
            onConfirm = categoryActions.onAddConfirm,
            onDismiss = categoryActions.onAddDismiss,
        )
    }

    uiState.paymentMethodsDialog?.let { state ->
        ColoredItemsDialog(
            title = "Formas",
            description = "Ficam na aba Configurações da planilha. Formas usadas em gastos " +
                "não podem ser removidas.",
            addLabel = "Nova Forma",
            state = state,
            items = uiState.paymentMethods.map { it.toColoredItem() },
            onAddClick = paymentMethodActions.onAddClick,
            onRemove = paymentMethodActions.onRemove,
            onDismiss = paymentMethodActions.onDismiss,
        )
    }

    // Depois do popup "Formas", para ficar por cima dele.
    uiState.addPaymentMethodDialog?.let { state ->
        AddColoredItemDialog(
            title = "Nova Forma",
            state = state,
            onNameChange = paymentMethodActions.onAddNameChange,
            onColorSelect = paymentMethodActions.onAddColorSelect,
            onHexChange = paymentMethodActions.onAddHexChange,
            onContentColorSelect = paymentMethodActions.onAddContentColorSelect,
            onAcceptsReimbursementChange = paymentMethodActions.onAddAcceptsReimbursementChange,
            onHidesReimbursementChange = paymentMethodActions.onAddHidesReimbursementChange,
            onConfirm = paymentMethodActions.onAddConfirm,
            onDismiss = paymentMethodActions.onAddDismiss,
        )
    }

    uiState.passwordDialog?.let { state ->
        ChangePasswordDialog(
            state = state,
            onCurrentPasswordChange = onCurrentPasswordChange,
            onNewPasswordChange = onNewPasswordChange,
            onConfirmPasswordChange = onConfirmPasswordChange,
            onDismiss = onPasswordDialogDismiss,
            onConfirm = onPasswordDialogConfirm,
        )
    }
}

/**
 * Linha "Tema do app   [menu suspenso]": o título à esquerda e o menu ocupando o resto
 * da largura. Ao tocar no menu, as opções abrem; a escolhida é aplicada na hora e o
 * menu fecha.
 */
@Composable
internal fun ThemeModeSetting(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        Text(
            text = "Tema do app",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(.5f)
        )
        LabeledDropdown(
            label = null,
            options = ThemeModeOptions.keys.toList(),
            selected = selected,
            optionLabel = { mode -> ThemeModeOptions.getValue(mode) },
            onSelected = onSelected,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.weight(.5f),
        )
    }
}

/**
 * Linha "Exibir valores   [switch]": mesma proporção das demais (metade para o título).
 * Desligado, os valores exibidos no app (lista, totais, detalhes) aparecem como "€ -,--";
 * os campos de digitação de valor continuam normais. É o inverso da preferência guardada
 * ("ocultar valores"), que também é alternada pelo olho da tela de listagem.
 */
@Composable
internal fun ShowAmountsSetting(
    showAmounts: Boolean,
    onShowAmountsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        Text(
            text = "Exibir valores",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(.5f),
        )
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(.5f),
        ) {
            Switch(checked = showAmounts, onCheckedChange = onShowAmountsChange)
        }
    }
}

/** Opções na ordem em que aparecem no menu. */
private val ThemeModeOptions = linkedMapOf(
    ThemeMode.DARK to "Dark",
    ThemeMode.LIGHT to "Light",
    ThemeMode.SYSTEM to "Padrão do sistema",
)

/** Exibido no lugar do login enquanto nenhum tiver sido salvo. */
private const val LOGIN_NOT_DEFINED = "Não definido"

/** A senha nunca é exibida; só a máscara. */
private const val MASKED_PASSWORD = "••••••••"

/** Exibido no lugar da URL enquanto não houver nem nas Configurações nem no local.properties. */
private const val URL_NOT_DEFINED = "Não definida"

/** Resumo das linhas "Áreas" e "Formas": "16 áreas", "1 forma" ou "Nenhuma". */
private fun itemsSummary(count: Int, singular: String, plural: String): String = when (count) {
    0 -> "Nenhuma"
    1 -> "1 $singular"
    else -> "$count $plural"
}

/** Exibido no lugar da senha enquanto nenhuma tiver sido salva. */
private const val PASSWORD_NOT_DEFINED = "Não definida"

// region Preview

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview(
    @PreviewParameter(SettingsUiStatePreviewParameterProvider::class) uiState: SettingsUiState,
) {
    MeusGastosTheme(darkTheme = uiState.themeMode == ThemeMode.DARK, dynamicColor = false) {
        SettingsContent(
            uiState = uiState,
            onThemeModeChanged = {},
            onHideAmountsChanged = {},
            onEditUrlClick = {},
            onUrlDialogValueChange = {},
            onUrlDialogDismiss = {},
            onUrlDialogConfirm = {},
            onUrlDialogRestoreDefault = {},
            onEditLoginClick = {},
            onLoginDialogValueChange = {},
            onLoginDialogDismiss = {},
            onLoginDialogConfirm = {},
            onEditPasswordClick = {},
            onCurrentPasswordChange = {},
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onPasswordDialogDismiss = {},
            onPasswordDialogConfirm = {},
            categoryActions = ColoredListActions.None,
            paymentMethodActions = ColoredListActions.None,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ThemeModeSettingPreview(
    @PreviewParameter(ThemeModePreviewParameterProvider::class) themeMode: ThemeMode,
) {
    MeusGastosTheme(darkTheme = themeMode == ThemeMode.DARK, dynamicColor = false) {
        ThemeModeSetting(
            selected = themeMode,
            onSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShowAmountsSettingPreview(
    @PreviewParameter(HideAmountsPreviewParameterProvider::class) showAmounts: Boolean,
) {
    MeusGastosTheme(dynamicColor = false) {
        ShowAmountsSetting(showAmounts = showAmounts, onShowAmountsChange = {})
    }
}

// endregion
