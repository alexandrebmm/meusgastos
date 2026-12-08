package com.bruthi.aleworld.meusgastos.feature.list.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.color.colors

/** Dados de uma etiqueta colorida. */
data class ColorTagPreviewData(
    val label: String,
    val colors: FieldColors,
)

/** Todas as Formas e todas as Áreas, com as cores da planilha. */
class ColorTagPreviewParameterProvider : PreviewParameterProvider<ColorTagPreviewData> {
    override val values: Sequence<ColorTagPreviewData> =
        PaymentMethod.entries.asSequence().map { ColorTagPreviewData(it.label, it.colors()) } +
            ExpenseCategory.entries.asSequence().map { ColorTagPreviewData(it.label, it.colors()) }
}
