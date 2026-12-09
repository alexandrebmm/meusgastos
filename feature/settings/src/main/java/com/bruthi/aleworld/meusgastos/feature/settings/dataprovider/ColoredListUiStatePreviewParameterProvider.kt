package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.feature.settings.AddColoredItemDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.ColoredItemsDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.ColoredListUiState
import com.bruthi.aleworld.meusgastos.feature.settings.toColoredItem

private val CATEGORY_ITEMS = DefaultCategories.all.map { it.toColoredItem() }

/**
 * Tela "Áreas": normal, removendo uma Área, com a confirmação aberta, com o aviso de Área
 * em uso e com o popup "Nova Área".
 */
class ColoredListUiStatePreviewParameterProvider : PreviewParameterProvider<ColoredListUiState> {
    override val values: Sequence<ColoredListUiState> = sequenceOf(
        ColoredListUiState(items = CATEGORY_ITEMS),
        ColoredListUiState(
            items = CATEGORY_ITEMS,
            listState = ColoredItemsDialogState(removingName = DefaultCategories.GIFT.name),
        ),
        ColoredListUiState(
            items = CATEGORY_ITEMS,
            listState = ColoredItemsDialogState(pendingRemovalName = DefaultCategories.LEISURE.name),
        ),
        ColoredListUiState(
            items = CATEGORY_ITEMS,
            listState = ColoredItemsDialogState(
                errorMessage = "Não dá para remover: há gastos com a Área Lazer.",
            ),
        ),
        ColoredListUiState(
            items = CATEGORY_ITEMS,
            addDialog = AddColoredItemDialogState(
                name = "Pets",
                backgroundColor = 0xFF8E7CC3,
                hexText = "#8e7cc3",
            ),
        ),
    )
}
