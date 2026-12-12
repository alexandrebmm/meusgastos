package com.bruthi.aleworld.meusgastos.feature.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.PaymentMethodTag
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.icon.ExpenseIcons
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.isReimbursement
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.ExpensePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.IconTextPreviewData
import com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider.IconTextPreviewParameterProvider

/**
 * Um gasto da lista, em duas linhas:
 *
 * ```
 * 08, terça-feira                    [ActivoBank] [Lazer]
 * 📍 Padaria       📄 Pães doces                  € 8,23
 * ```
 *
 * Forma e Área são etiquetas ([PaymentMethodTag]/[CategoryTag]) com as cores da planilha.
 * Sem forma (ex.: linha de ressarcimento), só a Área aparece; sem descrição, só o local;
 * sem preço, "—". Tocar no cartão chama [onClick] (abre os detalhes).
 *
 * Com [hideAmount] ("Ocultar valores"), o preço aparece como "€ •,••".
 *
 * Um gasto (ou edição) ainda não enviado à planilha ([Expense.isPendingSync]) mostra uma
 * nuvem com seta antes do dia.
 *
 * Linhas de ressarcimento têm um fundo levemente diferente (cor secundária suave do tema),
 * para se distinguirem dos gastos comuns.
 */
@Composable
internal fun ExpenseRow(
    expense: Expense,
    hideAmount: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = if (expense.isReimbursement) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    } else {
        CardDefaults.cardColors()
    }
    Card(onClick = onClick, colors = colors, modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (expense.isPendingSync) {
                    Icon(
                        imageVector = ExpenseIcons.CloudUpload,
                        contentDescription = stringResource(R.string.expense_row_pending_sync),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = expense.date.toDayLabel(),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                expense.paymentMethod?.let { method -> PaymentMethodTag(paymentMethod = method) }
                CategoryTag(category = expense.category)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconText(
                    icon = Icons.Filled.LocationOn,
                    contentDescription = stringResource(R.string.label_place),
                    text = expense.place,
                    modifier = Modifier.weight(1f),
                )
                if (expense.description.isNotBlank()) {
                    IconText(
                        icon = ExpenseIcons.Description,
                        contentDescription = stringResource(R.string.label_description),
                        text = expense.description,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = expense.amount?.toEuroLabel(hidden = hideAmount) ?: EMPTY_VALUE,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Ícone pequeno seguido do texto em uma linha (cortado com "…" se não couber). */
@Composable
internal fun IconText(
    icon: ImageVector,
    contentDescription: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text.ifBlank { EMPTY_VALUE },
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val EMPTY_VALUE = "—"

// region Preview

@Preview(showBackground = true)
@Composable
private fun ExpenseRowPreview(
    @PreviewParameter(ExpensePreviewParameterProvider::class) expense: Expense,
) {
    MeusGastosTheme(dynamicColor = false) {
        ExpenseRow(expense = expense, hideAmount = false, onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun IconTextPreview(
    @PreviewParameter(IconTextPreviewParameterProvider::class) data: IconTextPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        IconText(
            icon = data.icon,
            contentDescription = data.contentDescription,
            text = data.text,
        )
    }
}

// endregion
