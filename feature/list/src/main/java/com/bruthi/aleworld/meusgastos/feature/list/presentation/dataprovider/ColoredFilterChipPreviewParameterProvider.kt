package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.color.colors

/** Dados de uma opção do filtro. */
data class ColoredFilterChipPreviewData(
    val label: String,
    val colors: FieldColors,
    val selected: Boolean,
)

/** Forma e Área, marcadas e desmarcadas (incluindo Presente, de letra preta). */
class ColoredFilterChipPreviewParameterProvider :
    PreviewParameterProvider<ColoredFilterChipPreviewData> {
    override val values: Sequence<ColoredFilterChipPreviewData> = sequenceOf(
        ColoredFilterChipPreviewData("ActivoBank", DefaultPaymentMethods.ACTIVOBANK.colors(), selected = false),
        ColoredFilterChipPreviewData("ActivoBank", DefaultPaymentMethods.ACTIVOBANK.colors(), selected = true),
        ColoredFilterChipPreviewData("Lazer", DefaultCategories.LEISURE.colors(), selected = true),
        ColoredFilterChipPreviewData("Presente", DefaultCategories.GIFT.colors(), selected = true),
    )
}
