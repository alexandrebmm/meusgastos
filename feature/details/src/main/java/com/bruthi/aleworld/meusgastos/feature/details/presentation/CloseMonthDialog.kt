package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.CloseMonthDialogPreviewParameterProvider

/**
 * Confirmação do "Finalizar" de [monthLabel] (ex.: "Novembro/2026"): explica que a aba
 * ganha a linha "encerrado" e que o mês passa a ser só para consulta.
 */
@Composable
internal fun CloseMonthDialog(
    monthLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.details_close_month_title, monthLabel)) },
        text = { Text(stringResource(R.string.details_close_month_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.details_close_month))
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
private fun CloseMonthDialogPreview(
    @PreviewParameter(CloseMonthDialogPreviewParameterProvider::class) monthLabel: String,
) {
    MeusGastosTheme(dynamicColor = false) {
        CloseMonthDialog(
            monthLabel = monthLabel,
            onDismiss = {},
            onConfirm = {},
        )
    }
}

// endregion
