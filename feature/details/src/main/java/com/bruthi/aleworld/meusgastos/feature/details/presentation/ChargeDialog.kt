package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.CurrencyTextField
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PendingReimbursement
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider.ChargeDialogStatePreviewParameterProvider
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.format.DateTimeFormatter

/**
 * Popup "Cobrar": antes de enviar, confirma quanto a pessoa deve em cada ressarcimento,
 * sempre em euros. [amountTexts] guarda cada campo (id da linha → texto como o campo de
 * valor guarda, ex. "3,25"); começa com os valores já confirmados e vazio nos outros.
 */
data class ChargeDialogState(
    val debt: PersonDebt,
    val amountTexts: Map<Long, String>,
) {
    /** O valor digitado para [item], se for maior que zero. */
    fun amountOf(item: PendingReimbursement): BigDecimal? =
        amountTexts[item.id]?.replace(',', '.')?.toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /** Erro do campo de [item]: acima do valor do gasto original. */
    fun errorOf(item: PendingReimbursement): UiText? {
        val value = amountOf(item) ?: return null
        val max = item.originalAmount ?: return null
        return if (value > max) uiText(R.string.charge_amount_above_original, max.toEuroLabel()) else null
    }

    /** Todos os itens com valor válido: libera o "Enviar". */
    val isValid: Boolean
        get() = debt.items.all { amountOf(it) != null && errorOf(it) == null }

    /** Soma dos valores digitados. */
    val total: BigDecimal
        get() = debt.items.mapNotNull { amountOf(it) }.fold(BigDecimal.ZERO, BigDecimal::add)

    /** Id da linha → valor confirmado, para gravar. */
    fun confirmedAmounts(): Map<Long, BigDecimal> =
        debt.items.mapNotNull { item -> amountOf(item)?.let { item.id to it } }.toMap()

    /** A dívida com os valores confirmados, para montar a mensagem. */
    fun confirmedDebt(): PersonDebt =
        debt.copy(total = total, items = debt.items.map { it.copy(amount = amountOf(it)) })

    companion object {
        /** Abre o popup para [debt], com os valores já confirmados preenchidos. */
        fun from(debt: PersonDebt) = ChargeDialogState(
            debt = debt,
            amountTexts = debt.items.associate { it.id to (it.amount?.toAmountText() ?: "") },
        )
    }
}

/** "3,25": como o campo de valor guarda. */
internal fun BigDecimal.toAmountText(): String =
    setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

private val ItemDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
internal fun ChargeDialog(
    state: ChargeDialogState,
    onAmountChange: (id: Long, text: String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.charge_title, state.debt.personName().asString())) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(R.string.charge_message, state.debt.personName().asString()),
                    style = MaterialTheme.typography.bodyMedium,
                )
                state.debt.items.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${item.date.format(ItemDateFormatter)} · ${item.place}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        item.originalAmount?.let {
                            Text(
                                text = stringResource(R.string.charge_expense_amount, it.toEuroLabel()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CurrencyTextField(
                                label = stringResource(R.string.charge_returns),
                                value = state.amountTexts[item.id].orEmpty(),
                                onValueChange = { onAmountChange(item.id, it) },
                                showEmptyMask = false,
                                isError = state.errorOf(item) != null,
                                supportingText = state.errorOf(item)?.asString(),
                                modifier = Modifier.weight(1f),
                            )
                            val half = item.originalAmount?.takeIf { it.signum() > 0 }
                                ?.divide(BigDecimal(2), 2, RoundingMode.HALF_UP)
                            if (half != null) {
                                AssistChip(
                                    onClick = { onAmountChange(item.id, half.toAmountText()) },
                                    label = { Text(stringResource(R.string.charge_half)) },
                                )
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.charge_total, state.total.toEuroLabel()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.isValid) { Text(stringResource(R.string.charge_send_whatsapp)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ChargeDialogPreview(
    @PreviewParameter(ChargeDialogStatePreviewParameterProvider::class) state: ChargeDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ChargeDialog(state = state, onAmountChange = { _, _ -> }, onDismiss = {}, onConfirm = {})
    }
}

// endregion
