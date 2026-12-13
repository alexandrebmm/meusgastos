package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Um mês com nome curto e um com nome longo. */
class CloseMonthDialogPreviewParameterProvider : PreviewParameterProvider<String> {
    override val values: Sequence<String> = sequenceOf("Maio/2026", "Novembro/2026")
}
