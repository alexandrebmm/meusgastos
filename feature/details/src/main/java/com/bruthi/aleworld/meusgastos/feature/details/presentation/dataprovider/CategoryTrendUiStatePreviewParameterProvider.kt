package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.feature.details.presentation.CategoryTrendUiState

/**
 * Estados da "Evolução por Área": subindo com orçamento, 12 meses com meses só na
 * planilha, valores ocultos, sem nenhuma Área e carregando.
 */
class CategoryTrendUiStatePreviewParameterProvider : PreviewParameterProvider<CategoryTrendUiState> {
    private val categories = DefaultCategories.all
    private val food = previewCategoryTrend(
        DefaultCategories.FOOD, "450", "320.10", "298.40", "341.00", "377.85", "412.30", "180.20",
    )
    private val leisure = previewCategoryTrend(
        DefaultCategories.LEISURE, null,
        null, null, null, "90.00", "140.00", null, "60.50", "120.00", "86.90", "75.00", "140.00", "35.00",
    )

    override val values: Sequence<CategoryTrendUiState> = sequenceOf(
        CategoryTrendUiState(categories = categories, category = food.category, trend = food, isLoading = false),
        CategoryTrendUiState(
            categories = categories,
            category = leisure.category,
            monthCount = 12,
            trend = leisure,
            isLoading = false,
        ),
        CategoryTrendUiState(
            categories = categories,
            category = food.category,
            trend = food,
            hideAmounts = true,
            isLoading = false,
        ),
        CategoryTrendUiState(isLoading = false),
        CategoryTrendUiState(),
    )
}
