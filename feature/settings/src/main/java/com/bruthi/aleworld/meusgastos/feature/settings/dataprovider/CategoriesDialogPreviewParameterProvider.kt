package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.feature.settings.CategoriesDialogState

/** Dados do popup "Áreas". */
data class CategoriesDialogPreviewData(
    val state: CategoriesDialogState,
    val categories: List<ExpenseCategory> = DefaultCategories.all,
)

/** Lista normal, removendo uma Área e com o aviso de Área em uso. */
class CategoriesDialogPreviewParameterProvider :
    PreviewParameterProvider<CategoriesDialogPreviewData> {
    override val values: Sequence<CategoriesDialogPreviewData> = sequenceOf(
        CategoriesDialogPreviewData(CategoriesDialogState()),
        CategoriesDialogPreviewData(
            CategoriesDialogState(removingName = DefaultCategories.GIFT.name),
        ),
        CategoriesDialogPreviewData(
            CategoriesDialogState(
                errorMessage = "Não dá para remover: há gastos com a Área Lazer.",
            ),
        ),
    )
}
