package com.bruthi.aleworld.meusgastos.feature.list.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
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
        ColoredFilterChipPreviewData("ActivoBank", PaymentMethod.ACTIVOBANK.colors(), selected = false),
        ColoredFilterChipPreviewData("ActivoBank", PaymentMethod.ACTIVOBANK.colors(), selected = true),
        ColoredFilterChipPreviewData("Lazer", ExpenseCategory.LAZER.colors(), selected = true),
        ColoredFilterChipPreviewData("Presente", ExpenseCategory.PRESENTE.colors(), selected = true),
    )
}
