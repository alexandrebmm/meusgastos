package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.AddColoredItemDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.ColoredItemsDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.ColoredListKind
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.ColoredListUiState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.toColoredItem

/** Textos e estado de uma tela cheia de lista editável. */
data class ColoredListContentPreviewData(
    val kind: ColoredListKind,
    val uiState: ColoredListUiState,
)

private val CATEGORY_ITEMS = DefaultCategories.all.map { it.toColoredItem() }
private val PAYMENT_METHOD_ITEMS = DefaultPaymentMethods.all.map { it.toColoredItem() }

private fun categories(uiState: ColoredListUiState) =
    ColoredListContentPreviewData(kind = ColoredListKind.CATEGORIES, uiState = uiState)

private fun paymentMethods(uiState: ColoredListUiState) =
    ColoredListContentPreviewData(kind = ColoredListKind.PAYMENT_METHODS, uiState = uiState)

/**
 * Áreas: normal, removendo uma, com a confirmação aberta, com o aviso de Área em uso e
 * com "Nova Área". Formas: normal, com a confirmação aberta e com "Nova Forma".
 */
class ColoredListContentPreviewParameterProvider :
    PreviewParameterProvider<ColoredListContentPreviewData> {
    override val values: Sequence<ColoredListContentPreviewData> = sequenceOf(
        categories(ColoredListUiState(items = CATEGORY_ITEMS)),
        categories(
            ColoredListUiState(
                items = CATEGORY_ITEMS,
                listState = ColoredItemsDialogState(removingName = DefaultCategories.GIFT.name),
            ),
        ),
        categories(
            ColoredListUiState(
                items = CATEGORY_ITEMS,
                listState = ColoredItemsDialogState(pendingRemovalName = DefaultCategories.LEISURE.name),
            ),
        ),
        categories(
            ColoredListUiState(
                items = CATEGORY_ITEMS,
                listState = ColoredItemsDialogState(
                    errorMessage = ColoredListKind.CATEGORIES.inUseMessage(listOf("Lazer")),
                ),
            ),
        ),
        categories(
            ColoredListUiState(
                items = CATEGORY_ITEMS,
                addDialog = AddColoredItemDialogState(
                    name = "Pets",
                    backgroundColor = 0xFF8E7CC3,
                    hexText = "#8e7cc3",
                ),
            ),
        ),
        paymentMethods(ColoredListUiState(items = PAYMENT_METHOD_ITEMS)),
        paymentMethods(
            ColoredListUiState(
                items = PAYMENT_METHOD_ITEMS,
                listState = ColoredItemsDialogState(
                    pendingRemovalName = DefaultPaymentMethods.COVERFLEX.name,
                ),
            ),
        ),
        paymentMethods(
            ColoredListUiState(
                items = PAYMENT_METHOD_ITEMS,
                addDialog = AddColoredItemDialogState(
                    name = "Wise",
                    backgroundColor = 0xFF9FC5E8,
                    hexText = "#9fc5e8",
                    showsReimbursementOptions = true,
                    acceptsReimbursement = true,
                ),
            ),
        ),
    )
}
