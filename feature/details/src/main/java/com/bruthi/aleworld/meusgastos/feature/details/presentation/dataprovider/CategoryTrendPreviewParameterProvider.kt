package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.CategoryTrend
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.MonthAmount
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.trendMonths
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.trendOf
import java.math.BigDecimal
import java.time.YearMonth

/** Mês atual dos previews. */
internal val PreviewCurrentMonth: YearMonth = YearMonth.of(2026, 12)

/** Evolução de exemplo: [amounts] do mais antigo ao mês atual (null = sem dados). */
internal fun previewCategoryTrend(
    category: ExpenseCategory,
    limit: String?,
    vararg amounts: String?,
): CategoryTrend {
    val months = trendMonths(PreviewCurrentMonth, amounts.size).zip(amounts.toList()) { month, amount ->
        MonthAmount(month, amount?.let(::BigDecimal))
    }
    return CategoryTrend(
        category = category,
        months = months,
        monthlyLimit = limit?.let(::BigDecimal),
        trend = trendOf(months, PreviewCurrentMonth),
    )
}

/**
 * Evoluções: Alimentação subindo com orçamento (6 meses), Lazer com meses só na planilha
 * (12 meses) e uma Área sem gastos.
 */
class CategoryTrendPreviewParameterProvider : PreviewParameterProvider<CategoryTrend> {
    override val values: Sequence<CategoryTrend> = sequenceOf(
        previewCategoryTrend(DefaultCategories.FOOD, "450", "320.10", "298.40", "341.00", "377.85", "412.30", "180.20"),
        previewCategoryTrend(
            DefaultCategories.LEISURE, null,
            null, null, null, "90.00", "140.00", null, "60.50", "120.00", "86.90", "75.00", "140.00", "35.00",
        ),
        previewCategoryTrend(DefaultCategories.GIFT, null, "0", "0", "0", "0", "0", "0"),
    )
}
