package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.ColoredItem
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.toColoredItem

/** Dados de uma linha da tela cheia de uma lista editável. */
data class SwipeToRemoveItemRowPreviewData(
    val item: ColoredItem,
    val isRemoving: Boolean = false,
    val removeEnabled: Boolean = true,
)

/** Linha normal, removendo e com o gesto desligado (outro item sendo removido). */
class SwipeToRemoveItemRowPreviewParameterProvider :
    PreviewParameterProvider<SwipeToRemoveItemRowPreviewData> {
    override val values: Sequence<SwipeToRemoveItemRowPreviewData> = sequenceOf(
        SwipeToRemoveItemRowPreviewData(DefaultCategories.FOOD.toColoredItem()),
        SwipeToRemoveItemRowPreviewData(DefaultCategories.GIFT.toColoredItem(), isRemoving = true),
        SwipeToRemoveItemRowPreviewData(DefaultCategories.LEISURE.toColoredItem(), removeEnabled = false),
    )
}
