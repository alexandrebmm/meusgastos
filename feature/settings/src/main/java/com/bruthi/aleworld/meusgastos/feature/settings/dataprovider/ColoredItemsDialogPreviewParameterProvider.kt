package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.settings.ColoredItem
import com.bruthi.aleworld.meusgastos.feature.settings.ColoredItemsDialogState
import com.bruthi.aleworld.meusgastos.feature.settings.toColoredItem

/** Dados do popup com uma lista editável. */
data class ColoredItemsDialogPreviewData(
    val title: String,
    val description: String,
    val addLabel: String,
    val state: ColoredItemsDialogState,
    val items: List<ColoredItem>,
)

private val CATEGORY_ITEMS = DefaultCategories.all.map { it.toColoredItem() }
private val PAYMENT_METHOD_ITEMS = DefaultPaymentMethods.all.map { it.toColoredItem() }

/** Áreas (normal, removendo uma e com o aviso de Área em uso) e Formas. */
class ColoredItemsDialogPreviewParameterProvider :
    PreviewParameterProvider<ColoredItemsDialogPreviewData> {
    override val values: Sequence<ColoredItemsDialogPreviewData> = sequenceOf(
        categories(ColoredItemsDialogState()),
        categories(ColoredItemsDialogState(removingName = DefaultCategories.GIFT.name)),
        categories(
            ColoredItemsDialogState(errorMessage = "Não dá para remover: há gastos com a Área Lazer."),
        ),
        ColoredItemsDialogPreviewData(
            title = "Formas",
            description = "Ficam na aba Configurações da planilha. Formas usadas em gastos " +
                "não podem ser removidas.",
            addLabel = "Nova Forma",
            state = ColoredItemsDialogState(),
            items = PAYMENT_METHOD_ITEMS,
        ),
    )

    private fun categories(state: ColoredItemsDialogState) = ColoredItemsDialogPreviewData(
        title = "Áreas",
        description = "Ficam na aba Configurações da planilha. Áreas usadas em gastos " +
            "não podem ser removidas.",
        addLabel = "Nova Área",
        state = state,
        items = CATEGORY_ITEMS,
    )
}
