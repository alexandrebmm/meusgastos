package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.BLACK_CONTENT_COLOR
import com.bruthi.aleworld.meusgastos.feature.settings.WHITE_CONTENT_COLOR

/** Dados da escolha da cor da letra: a cor marcada (null = nenhuma, sem fundo escolhido). */
data class ContentColorSelectorPreviewData(
    val selected: Long?,
)

/** Nada marcado, letra branca e letra preta. */
class ContentColorSelectorPreviewParameterProvider :
    PreviewParameterProvider<ContentColorSelectorPreviewData> {
    override val values: Sequence<ContentColorSelectorPreviewData> = sequenceOf(
        ContentColorSelectorPreviewData(selected = null),
        ContentColorSelectorPreviewData(selected = WHITE_CONTENT_COLOR),
        ContentColorSelectorPreviewData(selected = BLACK_CONTENT_COLOR),
    )
}
