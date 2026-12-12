package com.bruthi.aleworld.meusgastos.feature.add.presentation.receipt.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Botão parado e lendo o recibo. */
class ReceiptScanButtonPreviewParameterProvider : PreviewParameterProvider<Boolean> {
    override val values: Sequence<Boolean> = sequenceOf(false, true)
}
