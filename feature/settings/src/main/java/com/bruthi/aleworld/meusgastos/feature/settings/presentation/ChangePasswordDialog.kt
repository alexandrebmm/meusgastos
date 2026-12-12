package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.icon.PasswordVisibilityIcons
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.PasswordDialogStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.PasswordFieldPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.PasswordFieldPreviewParameterProvider

/**
 * Popup "Alterar Senha" com Senha atual, Nova senha e Confirmar nova senha.
 *
 * - Senha atual errada: os 3 campos ficam com borda vermelha e a senha atual mostra o aviso;
 * - Nova senha: lista os critérios de segurança que ainda faltam;
 * - Confirmação: avisa quando não é idêntica à nova senha;
 * - "Alterar" só fica ativo quando [PasswordDialogState.canConfirm] e vira "Alterando…"
 *   enquanto a troca é enviada para a planilha;
 * - Falha de conexão com a planilha aparece em vermelho abaixo dos campos;
 * - Sem senha salva no celular ([PasswordDialogState.requiresCurrentPassword] = false), não
 *   há "Senha atual": a senha digitada é conferida com a célula B2 da planilha;
 * - Cada campo tem um olho para revelar/ocultar o que foi digitado. Todos começam ocultos
 *   e voltam a ficar ocultos sempre que o popup é reaberto.
 */
@Composable
internal fun ChangePasswordDialog(
    state: PasswordDialogState,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wrongPassword = state.isCurrentPasswordWrong
    val requiresCurrent = state.requiresCurrentPassword
    val showRequirements = state.newPassword.isNotEmpty() && state.missingRequirements.isNotEmpty()
    val showMismatch = state.confirmPassword.isNotEmpty() && !state.confirmationMatches

    var currentVisible by rememberSaveable { mutableStateOf(false) }
    var newVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.change_password_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                if (requiresCurrent) {
                    PasswordField(
                        label = stringResource(R.string.password_current),
                        value = state.currentPassword,
                        onValueChange = onCurrentPasswordChange,
                        passwordVisible = currentVisible,
                        onPasswordVisibleChange = { currentVisible = it },
                        isError = wrongPassword,
                        supportingText = if (wrongPassword) stringResource(R.string.password_current_wrong) else null,
                        imeAction = ImeAction.Next,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.password_no_saved),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                PasswordField(
                    label = stringResource(R.string.password_new),
                    value = state.newPassword,
                    onValueChange = onNewPasswordChange,
                    passwordVisible = newVisible,
                    onPasswordVisibleChange = { newVisible = it },
                    isError = wrongPassword || showRequirements,
                    supportingText = when {
                        wrongPassword && !requiresCurrent -> stringResource(R.string.password_mismatch_sheet)
                        showRequirements -> state.missingRequirements.missingRequirementsText()
                        else -> null
                    },
                    imeAction = ImeAction.Next,
                )
                PasswordField(
                    label = stringResource(R.string.password_confirm_new),
                    value = state.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    passwordVisible = confirmVisible,
                    onPasswordVisibleChange = { confirmVisible = it },
                    isError = wrongPassword || showMismatch,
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
                Text(stringResource(if (state.isSaving) R.string.changing else R.string.action_change))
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

/**
 * Campo de senha de uma linha, com teclado de senha. O olho no fim do campo alterna entre
 * mostrar o texto ([passwordVisible] = true) e mascará-lo com pontinhos.
 */
@Composable
internal fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibleChange: (Boolean) -> Unit,
    isError: Boolean,
    supportingText: String?,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
    onDone: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        supportingText = supportingText?.let { text -> { Text(text) } },
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = { onPasswordVisibleChange(!passwordVisible) }) {
                Icon(
                    imageVector = if (passwordVisible) {
                        PasswordVisibilityIcons.VisibilityOff
                    } else {
                        PasswordVisibilityIcons.Visibility
                    },
                    contentDescription = stringResource(
                        if (passwordVisible) R.string.password_hide else R.string.password_show,
                        label,
                    ),
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ChangePasswordDialogPreview(
    @PreviewParameter(PasswordDialogStatePreviewParameterProvider::class) state: PasswordDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ChangePasswordDialog(
            state = state,
            onCurrentPasswordChange = {},
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onDismiss = {},
            onConfirm = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PasswordFieldPreview(
    @PreviewParameter(PasswordFieldPreviewParameterProvider::class) data: PasswordFieldPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        PasswordField(
            label = data.label,
            value = data.value,
            onValueChange = {},
            passwordVisible = data.passwordVisible,
            onPasswordVisibleChange = {},
            isError = data.isError,
            supportingText = data.supportingText,
            imeAction = ImeAction.Done,
        )
    }
}

// endregion
