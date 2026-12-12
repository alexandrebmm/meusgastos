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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
        title = { Text("Configurar planilha") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = when {
                        state.appsScriptCode == null -> "Carregando o script…"
                        copied -> "O script do app foi copiado para a área de transferência."
                        else -> "Toque em \"Copiar script\" para copiar o script do app."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                SpreadsheetGuideSteps.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TextButton(
                    onClick = ::copyScript,
                    enabled = state.appsScriptCode != null,
                ) {
                    Text("Copiar script novamente")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenUrlSettings) { Text("Já tenho a URL") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Depois") }
            }
        },
        modifier = modifier,
    )
}

/** Passos do guia, na ordem em que o usuário faz no Google Drive. */
private val SpreadsheetGuideSteps = listOf(
    "No Google Drive, crie uma planilha nova (Novo > Planilhas Google).",
    "Na planilha, abra Extensões > Apps Script.",
    "Apague todo o conteúdo do arquivo Code.gs e cole o script copiado.",
    "Salve e clique em Implantar > Nova implantação. Em tipo, escolha \"App da Web\".",
    "Em \"Executar como\", escolha \"Eu\"; em \"Quem tem acesso\", \"Qualquer pessoa\". " +
        "Clique em Implantar e autorize o acesso pedido.",
    "Copie a URL do App da Web (termina em /exec).",
    "Volte aqui, toque em \"Já tenho a URL\" e cole a URL nas Configurações.",
)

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
        title = { Text("Configurar Credenciais") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = state.login,
                    onValueChange = onLoginChange,
                    label = { Text("Login") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                PasswordField(
                    label = "Senha",
                    value = state.password,
                    onValueChange = onPasswordChange,
                    passwordVisible = passwordVisible,
                    onPasswordVisibleChange = { passwordVisible = it },
                    isError = showRequirements,
                    supportingText = if (showRequirements) {
                        "Precisa ter " + state.missingRequirements.joinToString { it.description }
                    } else {
                        null
                    },
                    imeAction = ImeAction.Next,
                )
                PasswordField(
                    label = "Confirmar senha",
                    value = state.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    passwordVisible = confirmVisible,
                    onPasswordVisibleChange = { confirmVisible = it },
                    isError = showMismatch,
                    supportingText = if (showMismatch) "As senhas não são iguais" else null,
                    imeAction = ImeAction.Done,
                    onDone = { if (state.canConfirm) onConfirm() },
                )
                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.canConfirm) {
                Text(if (state.isSaving) "Confirmando…" else "Confirmar")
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
        title = { Text("Credenciais já configuradas") },
        text = {
            Text(
                "A planilha já tem a aba Configurações, então nada foi alterado. Consulte o " +
                    "login e a senha nessa aba (células A2 e B2) e informe-os depois em " +
                    "Configurações, aqui no app, ou apague a aba da planilha para configurar " +
                    "as credenciais de novo.",
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendi")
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
