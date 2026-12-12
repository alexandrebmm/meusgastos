package com.bruthi.aleworld.meusgastos.feature.details

import com.bruthi.aleworld.meusgastos.core.model.PersonDebt
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import java.time.format.DateTimeFormatter

private val ItemDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * Texto da cobrança enviada pelo WhatsApp: uma saudação, o total e um item por
 * ressarcimento pendente (data e Local do gasto, e o valor ou "valor a combinar").
 */
fun debtReminderMessage(debt: PersonDebt): String = buildString {
    append("Oi, ${debt.person}! ")
    append("Segue o que está pendente de ressarcimento")
    if (debt.total.signum() > 0) append(" (total: ${debt.total.toEuroLabel()})")
    append(":")
    debt.items.forEach { item ->
        append("\n• ${item.date.format(ItemDateFormatter)} – ${item.place}: ")
        append(item.amount?.toEuroLabel() ?: "valor a combinar")
    }
}

/** "Thiago te deve € 45,30" (com [hideAmounts], "€ •,••"). */
fun PersonDebt.headline(hideAmounts: Boolean): String =
    if (total.signum() > 0) {
        "$person te deve ${total.toEuroLabel(hideAmounts)}"
    } else {
        "$person tem ressarcimento pendente"
    }

/** "3 ressarcimentos pendentes, 1 sem valor". */
fun PersonDebt.itemsSummary(): String {
    val count = items.size
    val base = if (count == 1) "1 ressarcimento pendente" else "$count ressarcimentos pendentes"
    return when (unknownAmountCount) {
        0 -> base
        1 -> "$base, 1 sem valor"
        else -> "$base, $unknownAmountCount sem valor"
    }
}
