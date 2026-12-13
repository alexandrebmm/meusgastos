package com.bruthi.aleworld.meusgastos.feature.settings.presentation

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.SignInDialogStatePreviewParameterProvider

/**
 * Popup "Entrar", aberto ao tocar em Login ou Senha enquanto não há senha salva no
 * celular: o usuário digita o login e a senha que já estão na aba Configurações da
 * planilha.
 *
 * - "Entrar" só fica ativo com os dois campos preenchidos e vira "Entrando…" enquanto a
 *   planilha confere;
 * - Login ou senha recusados: os dois campos ficam com borda vermelha e o aviso aparece
 *   embaixo da senha;
 * - Falha de conexão com a planilha aparece em vermelho abaixo dos campos;
 * - A senha começa oculta, com o olho para revelá-la.
 */
@Composable
internal fun SignInDialog(
    state: SignInDialogState,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wrong = state.isWrongCredentials
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sign_in_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(R.string.sign_in_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = state.login,
                    onValueChange = onLoginChange,
                    label = { Text(stringResource(R.string.label_login)) },
                    singleLine = true,
                    isError = wrong,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                PasswordField(
                    label = stringResource(R.string.label_password),
                    value = state.password,
                    onValueChange = onPasswordChange,
                    passwordVisible = passwordVisible,
                    onPasswordVisibleChange = { passwordVisible = it },
                    isError = wrong,
                    supportingText = if (wrong) stringResource(R.string.sign_in_wrong_credentials) else null,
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
                Text(stringResource(if (state.isSigningIn) R.string.signing_in else R.string.action_sign_in))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun SignInDialogPreview(
    @PreviewParameter(SignInDialogStatePreviewParameterProvider::class) state: SignInDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        SignInDialog(
            state = state,
            onLoginChange = {},
            onPasswordChange = {},
            onDismiss = {},
            onConfirm = {},
        )
    }
}

// endregion
