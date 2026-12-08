package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.CredentialsSetupDialogStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.CredentialsSetupUiStatePreviewParameterProvider

/**
 * Popups do primeiro acesso, exibidos por cima de qualquer tela. Deve ser chamado uma vez,
 * na raiz da UI.
 */
@Composable
fun CredentialsSetupGate(
    viewModel: CredentialsSetupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CredentialsSetupContent(
        uiState = uiState,
        onLoginChange = viewModel::onLoginChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onConfirm = viewModel::onConfirm,
        onAlreadyConfiguredDismiss = viewModel::onAlreadyConfiguredDismiss,
    )
}

/** Conteúdo sem ViewModel: o popup de configuração e/ou o aviso de "já configurado". */
@Composable
internal fun CredentialsSetupContent(
    uiState: CredentialsSetupUiState,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onAlreadyConfiguredDismiss: () -> Unit,
) {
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
                    "login e a senha nessa aba (células B2 e B3) e informe-os depois em " +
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
private fun AlreadyConfiguredDialogPreview(
    @PreviewParameter(DarkThemePreviewParameterProvider::class) darkTheme: Boolean,
) {
    MeusGastosTheme(darkTheme = darkTheme, dynamicColor = false) {
        AlreadyConfiguredDialog(onDismiss = {})
    }
}

// endregion
