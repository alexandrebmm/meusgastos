package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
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
        title = { Text("Gasto repetido?") },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Salvar mesmo assim") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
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
