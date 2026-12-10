package com.bruthi.aleworld.meusgastos.core.ui.format

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val PtBr = Locale("pt", "BR")

/** "€ 1.234,56", no mesmo formato da planilha. */
fun BigDecimal.toEuroLabel(): String = "€ " + toAmountLabel()

/** Valor como exibido: [toEuroLabel] ou, com "Ocultar valores" ligado, [HIDDEN_AMOUNT]. */
fun BigDecimal.toEuroLabel(hidden: Boolean): String = if (hidden) HIDDEN_AMOUNT else toEuroLabel()

/** Exibido no lugar dos valores com "Ocultar valores" ligado (como a senha). */
const val HIDDEN_AMOUNT = "€ •,••"

/** "1.234,56": o valor sem o símbolo do euro. */
fun BigDecimal.toAmountLabel(): String =
    DecimalFormat("#,##0.00", DecimalFormatSymbols(PtBr)).format(this)
