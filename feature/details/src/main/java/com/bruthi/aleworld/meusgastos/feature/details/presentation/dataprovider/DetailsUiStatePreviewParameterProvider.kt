package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import com.bruthi.aleworld.meusgastos.feature.details.presentation.DetailsUiState
import java.math.BigDecimal
import java.time.YearMonth

private val sampleTotals = listOf(
    MonthlyTotal(YearMonth.of(2026, 4), BigDecimal.ZERO),
    MonthlyTotal(YearMonth.of(2026, 3), BigDecimal("987.65")),
    MonthlyTotal(YearMonth.of(2026, 2), BigDecimal("1111.11"), isOnDevice = false),
    MonthlyTotal(YearMonth.of(2026, 1), null, isOnDevice = false),
    MonthlyTotal(YearMonth.of(2025, 12), null, isOnDevice = false),
)

/** Com meses (um sincronizando) e quem deve, com os valores ocultos e sem nenhum mês. */
class DetailsUiStatePreviewParameterProvider : PreviewParameterProvider<DetailsUiState> {
    override val values: Sequence<DetailsUiState> = sequenceOf(
        DetailsUiState(
            monthlyTotals = sampleTotals,
            syncingMonths = setOf(YearMonth.of(2025, 12)),
            pendingDebts = samplePendingDebts,
            isLoading = false,
        ),
        DetailsUiState(
            monthlyTotals = sampleTotals,
            hideAmounts = true,
            pendingDebts = samplePendingDebts,
            isLoading = false,
        ),
        DetailsUiState(isLoading = false),
    )
}
