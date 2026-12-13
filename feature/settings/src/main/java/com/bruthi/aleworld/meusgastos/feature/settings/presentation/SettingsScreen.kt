package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.annotation.PluralsRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.biometric.BiometricAuthenticator
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledDropdown
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.BiometricSettingPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.BiometricSettingPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.HideAmountsPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.SettingsUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ThemeModePreviewParameterProvider

/**
 * Tela "Configurações": tema do app, login, senha, URL do Apps Script, Áreas, Formas,
 * "Gastos recorrentes", "Orçamentos", "Exibir valores" e "Biometria". [onCategoriesClick],
 * [onPaymentMethodsClick], [onRecurringExpensesClick], [onBudgetsClick] e [onBackupClick]
 * abrem as telas "Áreas", "Formas", "Gastos recorrentes", "Orçamentos" e "Backup".
 */
@Composable
fun SettingsScreen(
    onCategoriesClick: () -> Unit,
    onPaymentMethodsClick: () -> Unit,
    onRecurringExpensesClick: () -> Unit,
    onBudgetsClick: () -> Unit,
    onBackupClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val biometricsAvailable = remember { BiometricAuthenticator.isAvailable(context) }

    SettingsContent(
        uiState = uiState,
        biometricsAvailable = biometricsAvailable,
        onThemeModeChanged = viewModel::onThemeModeChanged,
        onHideAmountsChanged = viewModel::onHideAmountsChanged,
        onRequireBiometricsChange = { require ->
            if (biometricsAvailable) {
                // Ligar e desligar pedem a identificação: ninguém tira a proteção sem ela.
                BiometricAuthenticator.authenticate(
                    context = context,
                    title = context.getString(if (require) R.string.biometric_turn_on else R.string.biometric_turn_off),
                    subtitle = context.getString(R.string.biometric_confirm_identity),
                    onSuccess = { viewModel.onRequireBiometricsChanged(require) },
                )
            } else if (!require) {
                // Sem biometria nem bloqueio no celular, não há o que pedir para desligar.
                viewModel.onRequireBiometricsChanged(false)
            }
        },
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
        onSignInLoginChange = viewModel::onSignInLoginChange,
        onSignInPasswordChange = viewModel::onSignInPasswordChange,
        onSignInDialogDismiss = viewModel::onSignInDialogDismiss,
        onSignInDialogConfirm = viewModel::onSignInDialogConfirm,
        onCategoriesClick = onCategoriesClick,
        onPaymentMethodsClick = onPaymentMethodsClick,
        onRecurringExpensesClick = onRecurringExpensesClick,
        onBudgetsClick = onBudgetsClick,
        onBackupClick = onBackupClick,
        modifier = modifier,
    )
}

/**
 * Conteúdo da tela, sem ViewModel. Novas configurações entram aqui, uma abaixo da outra.
 * Os popups de login, senha e "Entrar" aparecem quando o respectivo estado em [uiState] não
 * é null. Sem senha salva no celular, tocar em Login ou Senha abre o "Entrar".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
    uiState: SettingsUiState,
    biometricsAvailable: Boolean,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onHideAmountsChanged: (Boolean) -> Unit,
    onRequireBiometricsChange: (Boolean) -> Unit,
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
    onSignInLoginChange: (String) -> Unit,
    onSignInPasswordChange: (String) -> Unit,
    onSignInDialogDismiss: () -> Unit,
    onSignInDialogConfirm: () -> Unit,
    onCategoriesClick: () -> Unit,
    onPaymentMethodsClick: () -> Unit,
    onRecurringExpensesClick: () -> Unit,
    onBudgetsClick: () -> Unit,
    onBackupClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_settings)) }) },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            ThemeModeSetting(
                selected = uiState.themeMode,
                onSelected = onThemeModeChanged,
            )
            CredentialSetting(
                label = stringResource(R.string.label_login),
                value = uiState.login.ifBlank { stringResource(R.string.not_defined_masculine) },
                onEditClick = onEditLoginClick,
            )
            CredentialSetting(
                label = stringResource(R.string.label_password),
                value = if (uiState.hasPassword) MASKED_PASSWORD else stringResource(R.string.not_defined_feminine),
                onEditClick = onEditPasswordClick,
            )
            CredentialSetting(
                label = stringResource(R.string.settings_apps_script_url),
                value = uiState.appsScriptUrl.ifBlank { stringResource(R.string.not_defined_feminine) },
                onEditClick = onEditUrlClick,
            )
            CredentialSetting(
                label = stringResource(R.string.categories_title),
                value = itemsSummary(uiState.categories.size, R.plurals.settings_categories_count),
                onEditClick = onCategoriesClick,
            )
            CredentialSetting(
                label = stringResource(R.string.payment_methods_title),
                value = itemsSummary(uiState.paymentMethods.size, R.plurals.settings_payment_methods_count),
                onEditClick = onPaymentMethodsClick,
            )
            CredentialSetting(
                label = stringResource(R.string.recurring_title),
                value = stringResource(R.string.settings_recurring_summary),
                onEditClick = onRecurringExpensesClick,
            )
            CredentialSetting(
                label = stringResource(R.string.settings_budgets),
                value = stringResource(R.string.settings_budgets_summary),
                onEditClick = onBudgetsClick,
            )
            CredentialSetting(
                label = stringResource(R.string.backup_title),
                value = stringResource(R.string.settings_backup_summary),
                onEditClick = onBackupClick,
            )
            HorizontalDivider()
            ShowAmountsSetting(
                showAmounts = !uiState.hideAmounts,
                onShowAmountsChange = { show -> onHideAmountsChanged(!show) },
            )
            BiometricSetting(
                requireBiometrics = uiState.requireBiometrics,
                available = biometricsAvailable,
                onRequireBiometricsChange = onRequireBiometricsChange,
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

    uiState.signInDialog?.let { state ->
        SignInDialog(
            state = state,
            onLoginChange = onSignInLoginChange,
            onPasswordChange = onSignInPasswordChange,
            onDismiss = onSignInDialogDismiss,
            onConfirm = onSignInDialogConfirm,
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
            text = stringResource(R.string.settings_theme),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(.5f)
        )
        val context = LocalContext.current
        LabeledDropdown(
            label = null,
            options = ThemeModeOptions.keys.toList(),
            selected = selected,
            optionLabel = { mode -> context.getString(ThemeModeOptions.getValue(mode)) },
            onSelected = onSelected,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.weight(.5f),
        )
    }
}

/**
 * Linha "Exibir valores   [switch]": mesma proporção das demais (metade para o título).
 * Desligado, os valores exibidos no app (lista, totais, detalhes) aparecem como "€ •,••";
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
            text = stringResource(R.string.settings_show_amounts),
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

/**
 * Linha "Biometria   [switch]": ligada, "Listar" e "Detalhes" pedem a digital, o rosto ou o
 * bloqueio de tela do celular. Embaixo, uma explicação; sem biometria nem bloqueio de tela
 * no celular ([available] false), o switch fica desativado (só dá para desligar).
 */
@Composable
internal fun BiometricSetting(
    requireBiometrics: Boolean,
    available: Boolean,
    onRequireBiometricsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_biometrics),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(.5f),
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.weight(.5f),
            ) {
                Switch(
                    checked = requireBiometrics,
                    onCheckedChange = onRequireBiometricsChange,
                    enabled = available || requireBiometrics,
                )
            }
        }
        Text(
            text = stringResource(
                if (available) R.string.settings_biometrics_on else R.string.settings_biometrics_unavailable,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Opções na ordem em que aparecem no menu (o texto de cada uma). */
private val ThemeModeOptions = linkedMapOf(
    ThemeMode.DARK to R.string.theme_dark,
    ThemeMode.LIGHT to R.string.theme_light,
    ThemeMode.SYSTEM to R.string.theme_system,
)

/** A senha nunca é exibida; só a máscara. */
private const val MASKED_PASSWORD = "••••••••"

/**
 * Resumo das linhas "Áreas" e "Formas": "16 áreas", "1 forma" ou "Nenhuma" ([pluralRes]
 * tem a forma no singular e no plural).
 */
@Composable
private fun itemsSummary(count: Int, @PluralsRes pluralRes: Int): String =
    if (count == 0) stringResource(R.string.settings_none) else pluralStringResource(pluralRes, count, count)

// region Preview

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview(
    @PreviewParameter(SettingsUiStatePreviewParameterProvider::class) uiState: SettingsUiState,
) {
    MeusGastosTheme(darkTheme = uiState.themeMode == ThemeMode.DARK, dynamicColor = false) {
        SettingsContent(
            uiState = uiState,
            biometricsAvailable = true,
            onThemeModeChanged = {},
            onHideAmountsChanged = {},
            onRequireBiometricsChange = {},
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
            onSignInLoginChange = {},
            onSignInPasswordChange = {},
            onSignInDialogDismiss = {},
            onSignInDialogConfirm = {},
            onCategoriesClick = {},
            onPaymentMethodsClick = {},
            onRecurringExpensesClick = {},
            onBudgetsClick = {},
            onBackupClick = {},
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

@Preview(showBackground = true)
@Composable
private fun BiometricSettingPreview(
    @PreviewParameter(BiometricSettingPreviewParameterProvider::class) data: BiometricSettingPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        BiometricSetting(
            requireBiometrics = data.requireBiometrics,
            available = data.available,
            onRequireBiometricsChange = {},
        )
    }
}

// endregion
