package com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt

import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.ReceiptData
import java.time.format.DateTimeFormatter

private val ReceiptDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * Aviso depois de ler o recibo: o que foi preenchido e o que não foi encontrado. Ex.:
 * "Lido do recibo: € 12,50 · 05/12/2026 · "Pingo Doce". Confira antes de salvar." ou
 * "Lido do recibo: € 12,50. Não encontrei a data e a loja. Confira antes de salvar."
 */
fun receiptReadMessage(receipt: ReceiptData): String {
    val found = listOfNotNull(
        receipt.total?.toEuroLabel(),
        receipt.date?.format(ReceiptDateFormatter),
        receipt.store?.let { "\"$it\"" },
    )
    val missing = listOfNotNull(
        "o total".takeIf { receipt.total == null },
        "a data".takeIf { receipt.date == null },
        "a loja".takeIf { receipt.store == null },
    )
    return buildString {
        append("Lido do recibo: ${found.joinToString(" · ")}.")
        if (missing.isNotEmpty()) append(" Não encontrei ${missing.joinToStringWithAnd()}.")
        append(" Confira antes de salvar.")
    }
}

/** "a", "a e b", "a, b e c". */
private fun List<String>.joinToStringWithAnd(): String =
    if (size <= 1) joinToString() else dropLast(1).joinToString(", ") + " e " + last()
