package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.settings.ColoredItem
import com.bruthi.aleworld.meusgastos.feature.settings.toColoredItem

/** Dados de uma linha do popup com uma lista editável. */
data class ColoredItemRowPreviewData(
    val item: ColoredItem,
    val isRemoving: Boolean = false,
    val removeEnabled: Boolean = true,
)

/** Linha normal, removendo e com a lixeira desativada (outro item sendo removido). */
class ColoredItemRowPreviewParameterProvider : PreviewParameterProvider<ColoredItemRowPreviewData> {
    override val values: Sequence<ColoredItemRowPreviewData> = sequenceOf(
        ColoredItemRowPreviewData(DefaultCategories.FOOD.toColoredItem()),
        ColoredItemRowPreviewData(DefaultPaymentMethods.COVERFLEX.toColoredItem(), isRemoving = true),
        ColoredItemRowPreviewData(DefaultCategories.LEISURE.toColoredItem(), removeEnabled = false),
    )
}
