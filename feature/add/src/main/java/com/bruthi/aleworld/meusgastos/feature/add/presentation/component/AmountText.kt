package com.bruthi.aleworld.meusgastos.feature.add.presentation.component

import java.math.BigDecimal
import java.math.RoundingMode

/** "1234,56": o valor como o campo de Valor guarda (vírgula, sem separador de milhar). */
fun BigDecimal.toAmountText(): String =
    setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')
