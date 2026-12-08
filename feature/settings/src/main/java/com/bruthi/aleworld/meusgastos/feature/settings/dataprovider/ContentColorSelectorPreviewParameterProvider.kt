package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.CATEGORY_BLACK_CONTENT
import com.bruthi.aleworld.meusgastos.feature.settings.CATEGORY_WHITE_CONTENT

/** Dados da escolha da cor da letra: a cor marcada (null = nenhuma, sem fundo escolhido). */
data class ContentColorSelectorPreviewData(
    val selected: Long?,
)

/** Nada marcado, letra branca e letra preta. */
class ContentColorSelectorPreviewParameterProvider :
    PreviewParameterProvider<ContentColorSelectorPreviewData> {
    override val values: Sequence<ContentColorSelectorPreviewData> = sequenceOf(
        ContentColorSelectorPreviewData(selected = null),
        ContentColorSelectorPreviewData(selected = CATEGORY_WHITE_CONTENT),
        ContentColorSelectorPreviewData(selected = CATEGORY_BLACK_CONTENT),
    )
}
