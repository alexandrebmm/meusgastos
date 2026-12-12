package com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt

import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.format.toEuroLabel
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.joinWithAnd
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.ReceiptData
import java.time.format.DateTimeFormatter

private val ReceiptDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * Aviso depois de ler o recibo: o que foi preenchido e o que não foi encontrado. Ex.:
 * "Lido do recibo: € 12,50 · 05/12/2026 · "Pingo Doce". Confira antes de salvar." ou
 * "Lido do recibo: € 12,50. Não encontrei a data e a loja. Confira antes de salvar."
 */
fun receiptReadMessage(receipt: ReceiptData): UiText {
    val found = listOfNotNull(
        receipt.total?.toEuroLabel()?.toUiText(),
        receipt.date?.format(ReceiptDateFormatter)?.toUiText(),
        receipt.store?.let { uiText(R.string.quoted, it) },
    )
    val missing = listOfNotNull(
        uiText(R.string.receipt_missing_total).takeIf { receipt.total == null },
        uiText(R.string.receipt_missing_date).takeIf { receipt.date == null },
        uiText(R.string.receipt_missing_store).takeIf { receipt.store == null },
    )
    return UiText.Joined(
        parts = listOfNotNull(
            uiText(R.string.receipt_read, UiText.Joined(found, separator = DOT_SEPARATOR)),
            missing.takeIf { it.isNotEmpty() }?.let { uiText(R.string.receipt_not_found, it.joinWithAnd()) },
            uiText(R.string.receipt_check_before_saving),
        ),
        separator = "",
    )
}

private const val DOT_SEPARATOR = " · "
