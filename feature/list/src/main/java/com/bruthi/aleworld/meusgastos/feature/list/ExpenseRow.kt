package com.bruthi.aleworld.meusgastos.feature.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.dataprovider.ExpensePreviewParameterProvider

/**
 * Um gasto da lista:
 *
 * ```
 * 08/dez/2026                 € 12,50
 * Forma: Revolut   Área: Alimentação
 * Local: Pingo Doce
 * Descrição: compras da semana
 * ```
 *
 * Campos vazios (ex.: preço e forma da linha de ressarcimento) aparecem como "—".
 */
@Composable
internal fun ExpenseRow(
    expense: Expense,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = expense.date.toDateLabel(),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = expense.amount?.toEuroLabel() ?: EMPTY_VALUE,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = labeled("Forma", expense.paymentMethod?.label),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = labeled("Área", expense.category.label),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = labeled("Local", expense.place),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = labeled("Descrição", expense.description),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** "Rótulo: valor", com o rótulo em negrito; valor vazio vira [EMPTY_VALUE]. */
private fun labeled(label: String, value: String?): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$label: ") }
    append(value?.takeIf { it.isNotBlank() } ?: EMPTY_VALUE)
}

private const val EMPTY_VALUE = "—"

// region Preview

@Preview(showBackground = true)
@Composable
private fun ExpenseRowPreview(
    @PreviewParameter(ExpensePreviewParameterProvider::class) expense: Expense,
) {
    MeusGastosTheme(dynamicColor = false) {
        ExpenseRow(expense = expense)
    }
}

// endregion
