package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.core.ui.theme.dataprovider.DarkThemePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.CredentialsSetupDialogStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.CredentialsSetupUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.SpreadsheetGuideStatePreviewParameterProvider

/**
 * Popups do primeiro acesso, exibidos por cima de qualquer tela. Deve ser chamado uma vez,
 * na raiz da UI. [onNavigateToSettings] leva à tela de Configurações, onde o popup da URL
 * do Apps Script abre sozinho (ver [SettingsRequests]).
 */
@Composable
fun CredentialsSetupGate(
    onNavigateToSettings: () -> Unit,
    viewModel: CredentialsSetupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CredentialsSetupContent(
        uiState = uiState,
        onGuideOpenUrlSettings = {
            viewModel.onGuideOpenUrlSettings()
            onNavigateToSettings()
        },
        onGuideDismiss = viewModel::onGuideDismiss,
        onLoginChange = viewModel::onLoginChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onConfirm = viewModel::onConfirm,
        onAlreadyConfiguredDismiss = viewModel::onAlreadyConfiguredDismiss,
    )
}

/**
 * Conteúdo sem ViewModel: o guia "Configurar planilha", o popup de configuração e/ou o
 * aviso de "já configurado".
 */
@Composable
internal fun CredentialsSetupContent(
    uiState: CredentialsSetupUiState,
    onGuideOpenUrlSettings: () -> Unit,
    onGuideDismiss: () -> Unit,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onAlreadyConfiguredDismiss: () -> Unit,
) {
    uiState.spreadsheetGuide?.let { guide ->
        SpreadsheetGuideDialog(
            state = guide,
            onOpenUrlSettings = onGuideOpenUrlSettings,
            onDismiss = onGuideDismiss,
        )
    }
    uiState.setupDialog?.let { state ->
        CredentialsSetupDialog(
            state = state,
            onLoginChange = onLoginChange,
            onPasswordChange = onPasswordChange,
            onConfirmPasswordChange = onConfirmPasswordChange,
            onConfirm = onConfirm,
        )
    }
    if (uiState.showAlreadyConfigured) {
        AlreadyConfiguredDialog(onDismiss = onAlreadyConfiguredDismiss)
    }
}

/**
 * Guia "Configurar planilha", para quando ainda não há URL do Apps Script. Ao abrir, copia
 * o script inteiro (Code.gs) para a área de transferência e explica como criar a planilha,
 * colar o script e implantá-lo. "Já tenho a URL" leva às Configurações para colar a URL;
 * "Depois" fecha o guia nesta abertura do app.
 */
@Composable
internal fun SpreadsheetGuideDialog(
    state: SpreadsheetGuideState,
    onOpenUrlSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val copyToClipboard = rememberAppsScriptCopier()
    var copied by rememberSaveable { mutableStateOf(false) }

    fun copyScript() {
        val code = state.appsScriptCode ?: return
        copyToClipboard(code) { copied = true }
    }

    // Copia assim que o script estiver carregado.
    LaunchedEffect(state.appsScriptCode) { if (!copied) copyScript() }

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text(stringResource(R.string.guide_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = when {
                        state.appsScriptCode == null -> stringResource(R.string.guide_loading_script)
                        copied -> stringResource(R.string.guide_script_copied)
                        else -> stringResource(R.string.guide_tap_copy_script)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                stringArrayResource(R.array.spreadsheet_guide_steps).forEachIndexed { index, step ->
                    Text(
                        text = stringResource(R.string.guide_step, index + 1, step),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TextButton(
                    onClick = ::copyScript,
                    enabled = state.appsScriptCode != null,
                ) {
                    Text(stringResource(R.string.guide_copy_again))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenUrlSettings) { Text(stringResource(R.string.guide_have_url)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.guide_later)) }
            }
        },
        modifier = modifier,
    )
}

/**
 * Popup "Configurar Credenciais": Login, Senha e Confirmar senha, só com o botão
 * "Confirmar". Não fecha com o voltar nem tocando fora: só sai confirmando.
 */
@Composable
internal fun CredentialsSetupDialog(
    state: CredentialsSetupDialogState,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showRequirements = state.password.isNotEmpty() && state.missingRequirements.isNotEmpty()
    val showMismatch = state.confirmPassword.isNotEmpty() && !state.confirmationMatches

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
        title = { Text(stringResource(R.string.setup_credentials_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = state.login,
                    onValueChange = onLoginChange,
                    label = { Text(stringResource(R.string.label_login)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                PasswordField(
                    label = stringResource(R.string.label_password),
                    value = state.password,
                    onValueChange = onPasswordChange,
                    passwordVisible = passwordVisible,
                    onPasswordVisibleChange = { passwordVisible = it },
                    isError = showRequirements,
                    supportingText = if (showRequirements) {
                        state.missingRequirements.missingRequirementsText()
                    } else {
                        null
                    },
                    imeAction = ImeAction.Next,
                )
                PasswordField(
                    label = stringResource(R.string.password_confirm),
                    value = state.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    passwordVisible = confirmVisible,
                    onPasswordVisibleChange = { confirmVisible = it },
                    isError = showMismatch,
                    supportingText = if (showMismatch) stringResource(R.string.password_not_equal) else null,
                    imeAction = ImeAction.Done,
                    onDone = { if (state.canConfirm) onConfirm() },
                )
                state.errorMessage?.let { message ->
                    Text(
                        text = message.asString(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.canConfirm) {
                Text(stringResource(if (state.isSaving) R.string.confirming else R.string.action_confirm))
            }
        },
        modifier = modifier,
    )
}

/** Aviso de que a planilha já tinha a aba Configurações; nada foi alterado. */
@Composable
internal fun AlreadyConfiguredDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.already_configured_title)) },
        text = {
            Text(stringResource(R.string.already_configured_message))
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_understood))
            }
        },
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun CredentialsSetupContentPreview(
    @PreviewParameter(CredentialsSetupUiStatePreviewParameterProvider::class) uiState: CredentialsSetupUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        CredentialsSetupContent(
            uiState = uiState,
            onGuideOpenUrlSettings = {},
            onGuideDismiss = {},
            onLoginChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onConfirm = {},
            onAlreadyConfiguredDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CredentialsSetupDialogPreview(
    @PreviewParameter(CredentialsSetupDialogStatePreviewParameterProvider::class) state: CredentialsSetupDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        CredentialsSetupDialog(
            state = state,
            onLoginChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onConfirm = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SpreadsheetGuideDialogPreview(
    @PreviewParameter(SpreadsheetGuideStatePreviewParameterProvider::class) state: SpreadsheetGuideState,
) {
    MeusGastosTheme(dynamicColor = false) {
        SpreadsheetGuideDialog(
            state = state,
            onOpenUrlSettings = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AlreadyConfiguredDialogPreview(
    @PreviewParameter(DarkThemePreviewParameterProvider::class) darkTheme: Boolean,
) {
    MeusGastosTheme(darkTheme = darkTheme, dynamicColor = false) {
        AlreadyConfiguredDialog(onDismiss = {})
    }
}

// endregion
