package com.bruthi.aleworld.meusgastos.feature.details.presentation

import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.pluralText
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import java.time.format.DateTimeFormatter

private val ItemDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/** Nome da pessoa ou, se o Local não trouxer nome, "Sem nome". */
fun PersonDebt.personName(): UiText =
    if (person.isBlank()) uiText(R.string.unknown_person) else person.toUiText()

/**
 * Texto da cobrança enviada pelo WhatsApp: uma saudação, o total e um item por
 * ressarcimento pendente (data e Local do gasto, e o valor ou "valor a confirmar").
 */
fun debtReminderMessage(debt: PersonDebt): UiText = UiText.Joined(
    parts = buildList {
        add(uiText(R.string.debt_reminder_greeting, debt.personName()))
        if (debt.total.signum() > 0) add(uiText(R.string.debt_reminder_total, debt.total.toEuroLabel()))
        add(":".toUiText())
        debt.items.forEach { item ->
            add(
                uiText(
                    R.string.debt_reminder_item,
                    item.date.format(ItemDateFormatter),
                    item.place,
                    item.amount?.toEuroLabel()?.toUiText() ?: uiText(R.string.debt_value_to_confirm),
                ),
            )
        }
    },
    separator = "",
)

/** "Thiago te deve € 45,30" (com [hideAmounts], "€ •,••"). */
fun PersonDebt.headline(hideAmounts: Boolean): UiText =
    if (total.signum() > 0) {
        uiText(R.string.debt_owes, personName(), total.toEuroLabel(hideAmounts))
    } else {
        uiText(R.string.debt_amount_to_confirm, personName())
    }

/** "3 ressarcimentos pendentes, 1 a confirmar". */
fun PersonDebt.itemsSummary(): UiText {
    val base = pluralText(R.plurals.debt_pending_count, items.size)
    return if (unknownAmountCount == 0) {
        base
    } else {
        uiText(R.string.debt_items_with_unknown, base, unknownAmountCount)
    }
}
