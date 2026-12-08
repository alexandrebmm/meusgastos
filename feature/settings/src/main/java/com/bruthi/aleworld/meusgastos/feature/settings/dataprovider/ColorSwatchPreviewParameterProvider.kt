package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma bolinha de cor da paleta. */
data class ColorSwatchPreviewData(
    val color: Long,
    val selected: Boolean,
)

/** Cor escura e clara, escolhidas ou não (o ✓ muda de cor conforme o fundo). */
class ColorSwatchPreviewParameterProvider : PreviewParameterProvider<ColorSwatchPreviewData> {
    override val values: Sequence<ColorSwatchPreviewData> = sequenceOf(
        ColorSwatchPreviewData(color = 0xFF3D85C6, selected = false),
        ColorSwatchPreviewData(color = 0xFF3D85C6, selected = true),
        ColorSwatchPreviewData(color = 0xFF00FFFF, selected = true),
    )
}
