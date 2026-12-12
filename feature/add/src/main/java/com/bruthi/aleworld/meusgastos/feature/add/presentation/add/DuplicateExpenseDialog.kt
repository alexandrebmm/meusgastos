package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.dataprovider.DuplicateExpenseDialogPreviewParameterProvider

/**
 * Popup "Gasto repetido?" exibido ao salvar quando já existe um gasto com a mesma data,
 * valor e Local ([message], ver [duplicateWarningMessage]). "Salvar mesmo assim" grava;
 * "Cancelar" volta ao formulário sem perder nada.
 */
@Composable
internal fun DuplicateExpenseDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.duplicate_title)) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.duplicate_save_anyway)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun DuplicateExpenseDialogPreview(
    @PreviewParameter(DuplicateExpenseDialogPreviewParameterProvider::class) message: String,
) {
    MeusGastosTheme(dynamicColor = false) {
        DuplicateExpenseDialog(message = message, onConfirm = {}, onDismiss = {})
    }
}

// endregion
