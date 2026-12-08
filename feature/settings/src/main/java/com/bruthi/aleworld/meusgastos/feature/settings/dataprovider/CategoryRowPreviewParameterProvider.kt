package com.bruthi.aleworld.meusgastos.feature.settings.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory

/** Dados de uma linha do popup "Áreas". */
data class CategoryRowPreviewData(
    val category: ExpenseCategory,
    val isRemoving: Boolean = false,
    val removeEnabled: Boolean = true,
)

/** Linha normal, removendo e com a lixeira desativada (outra Área sendo removida). */
class CategoryRowPreviewParameterProvider : PreviewParameterProvider<CategoryRowPreviewData> {
    override val values: Sequence<CategoryRowPreviewData> = sequenceOf(
        CategoryRowPreviewData(DefaultCategories.FOOD),
        CategoryRowPreviewData(DefaultCategories.GIFT, isRemoving = true),
        CategoryRowPreviewData(DefaultCategories.LEISURE, removeEnabled = false),
    )
}
