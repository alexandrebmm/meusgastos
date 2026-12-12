package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma bolinha de cor da paleta. */
data class ColorSwatchPreviewData(
    val color: Long,
    val selected: Boolean,
)

/**
 * Cor escura escolhida ou não, cor clara escolhida (o ✓ muda de cor conforme o fundo) e o
 * branco (o contorno fino mantém a bolinha visível).
 */
class ColorSwatchPreviewParameterProvider : PreviewParameterProvider<ColorSwatchPreviewData> {
    override val values: Sequence<ColorSwatchPreviewData> = sequenceOf(
        ColorSwatchPreviewData(color = 0xFF3D85C6, selected = false),
        ColorSwatchPreviewData(color = 0xFF3D85C6, selected = true),
        ColorSwatchPreviewData(color = 0xFF00FFFF, selected = true),
        ColorSwatchPreviewData(color = 0xFFFFFFFF, selected = false),
    )
}
