package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.PendingDebtsCardPreviewData
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.PendingDebtsCardPreviewParameterProvider
import java.time.format.DateTimeFormatter

private val ShortDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * Cartão "A receber" da tela "Detalhes": uma linha por pessoa ("Thiago te deve € 45,30" e
 * quantos ressarcimentos), com o botão "Cobrar" ([onCharge], que manda a cobrança pelo
 * WhatsApp, depois de confirmar os valores). Tocar na pessoa mostra ou esconde os
 * ressarcimentos dela, com quanto devolve de cada gasto, negativo como todo valor de
 * ressarcimento ("€ -3,25 de € 6,50"), ou "a confirmar".
 */
@Composable
internal fun PendingDebtsCard(
    debts: List<PersonDebt>,
    hideAmounts: Boolean,
    onCharge: (PersonDebt) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = stringResource(R.string.debts_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            debts.forEachIndexed { index, debt ->
                if (index > 0) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                PersonDebtRow(debt = debt, hideAmounts = hideAmounts, onCharge = { onCharge(debt) })
            }
        }
    }
}

/** Uma pessoa: o quanto deve, o resumo, "Cobrar" e, aberta, a lista dos ressarcimentos. */
@Composable
private fun PersonDebtRow(
    debt: PersonDebt,
    hideAmounts: Boolean,
    onCharge: () -> Unit,
) {
    var expanded by rememberSaveable(debt.person) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = debt.headline(hideAmounts).asString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = debt.itemsSummary().asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledTonalButton(onClick = onCharge, modifier = Modifier.padding(start = 8.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(16.dp),
                )
                Text(stringResource(R.string.debts_charge))
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                debt.items.forEach { item ->
                    Row {
                        Text(
                            text = "${item.date.format(ShortDateFormatter)}  ${item.place}",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = item.amount?.let { amount ->
                                // Na tela, o valor do ressarcimento aparece negativo.
                                val value = amount.abs().negate().toEuroLabel(hideAmounts)
                                item.originalAmount?.let {
                                    stringResource(R.string.debt_amount_of_original, value, it.toEuroLabel(hideAmounts))
                                } ?: value
                            } ?: stringResource(R.string.debt_to_confirm),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (item.amount == null) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
            }
        }
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun PendingDebtsCardPreview(
    @PreviewParameter(PendingDebtsCardPreviewParameterProvider::class) data: PendingDebtsCardPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        PendingDebtsCard(debts = data.debts, hideAmounts = data.hideAmounts, onCharge = {})
    }
}

// endregion
