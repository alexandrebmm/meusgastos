package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.color.colors

/** Dados de uma etiqueta colorida; [large] usa o tamanho do popup de detalhes. */
data class ColorTagPreviewData(
    val label: String,
    val colors: FieldColors,
    val large: Boolean = false,
)

/** Todas as Formas e todas as Áreas (tamanho pequeno), mais uma de cada no tamanho grande. */
class ColorTagPreviewParameterProvider : PreviewParameterProvider<ColorTagPreviewData> {
    override val values: Sequence<ColorTagPreviewData> =
        DefaultPaymentMethods.all.asSequence().map { ColorTagPreviewData(it.label, it.colors()) } +
            DefaultCategories.all.asSequence().map { ColorTagPreviewData(it.label, it.colors()) } +
            sequenceOf(
                ColorTagPreviewData(
                    label = DefaultPaymentMethods.REVOLUT.label,
                    colors = DefaultPaymentMethods.REVOLUT.colors(),
                    large = true,
                ),
                ColorTagPreviewData(
                    label = DefaultCategories.LEISURE.label,
                    colors = DefaultCategories.LEISURE.colors(),
                    large = true,
                ),
            )
}
