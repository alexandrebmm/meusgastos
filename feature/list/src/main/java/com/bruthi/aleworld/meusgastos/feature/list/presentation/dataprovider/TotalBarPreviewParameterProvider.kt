package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Textos da barra de totais. */
data class TotalBarPreviewData(
    val total: String,
    val filteredSummary: String?,
)

/** Sem filtro e com filtro. */
class TotalBarPreviewParameterProvider : PreviewParameterProvider<TotalBarPreviewData> {
    override val values: Sequence<TotalBarPreviewData> = sequenceOf(
        TotalBarPreviewData(total = "€ 1.000,00", filteredSummary = null),
        TotalBarPreviewData(total = "€ 1.000,00", filteredSummary = "€ 123,45 (12,3%)"),
    )
}
