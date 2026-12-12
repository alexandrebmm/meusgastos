package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.details.presentation.ChargeDialogState

/** Popup "Cobrar": com um valor a confirmar e com um valor acima do gasto. */
class ChargeDialogStatePreviewParameterProvider : PreviewParameterProvider<ChargeDialogState> {
    private val maria = samplePendingDebts[1]

    override val values: Sequence<ChargeDialogState> = sequenceOf(
        ChargeDialogState.from(samplePendingDebts[0]),
        ChargeDialogState.from(maria),
        ChargeDialogState(maria, mapOf(3L to "6,00", 4L to "99,00")),
    )
}
