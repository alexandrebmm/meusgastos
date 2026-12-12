package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.color.CategoryPalette

/** Dados da grade da paleta: a cor marcada (null = nenhuma). */
data class ColorPalettePreviewData(
    val selected: Long?,
)

/** Paleta sem nada marcado e com uma cor viva marcada. */
class ColorPalettePreviewParameterProvider : PreviewParameterProvider<ColorPalettePreviewData> {
    override val values: Sequence<ColorPalettePreviewData> = sequenceOf(
        ColorPalettePreviewData(selected = null),
        ColorPalettePreviewData(selected = CategoryPalette[17]),
    )
}
