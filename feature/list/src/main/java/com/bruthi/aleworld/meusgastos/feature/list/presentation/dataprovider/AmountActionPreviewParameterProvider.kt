package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import java.math.BigDecimal

/** Estado do campo Valor que decide o botão exibido. */
data class AmountActionPreviewData(
    val amountText: String,
    val suggestedAmount: BigDecimal?,
)

/** Vazio com sugestão (✓) e preenchido (✕). */
class AmountActionPreviewParameterProvider : PreviewParameterProvider<AmountActionPreviewData> {
    override val values: Sequence<AmountActionPreviewData> = sequenceOf(
        AmountActionPreviewData(amountText = "", suggestedAmount = BigDecimal("1.50")),
        AmountActionPreviewData(amountText = "1,50", suggestedAmount = BigDecimal("1.50")),
    )
}
