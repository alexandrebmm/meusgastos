package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.LoginDialogStatePreviewParameterProvider

/** Popup "Alterar Login": "Alterar" só fica ativo com um login preenchido. */
@Composable
internal fun ChangeLoginDialog(
    state: LoginDialogState,
    onLoginChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Alterar Login") },
        text = {
            OutlinedTextField(
                value = state.login,
                onValueChange = onLoginChange,
                label = { Text("Login") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { if (state.canConfirm) onConfirm() },
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.canConfirm) {
                Text("Alterar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ChangeLoginDialogPreview(
    @PreviewParameter(LoginDialogStatePreviewParameterProvider::class) state: LoginDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ChangeLoginDialog(
            state = state,
            onLoginChange = {},
            onDismiss = {},
            onConfirm = {},
        )
    }
}

// endregion
