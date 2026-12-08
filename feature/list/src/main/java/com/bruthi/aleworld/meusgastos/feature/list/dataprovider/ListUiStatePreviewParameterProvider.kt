package com.bruthi.aleworld.meusgastos.feature.list.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.list.ListUiState
import java.time.YearMonth

/** Mês com gastos, sincronizando e nenhum gasto no celular (menu vazio). */
class ListUiStatePreviewParameterProvider : PreviewParameterProvider<ListUiState> {
    override val values: Sequence<ListUiState> = sequenceOf(
        ListUiState(
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11), YearMonth.of(2026, 9)),
            expenses = SampleExpenses.all,
        ),
        ListUiState(
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            isSyncing = true,
        ),
        ListUiState(
            selectedMonth = YearMonth.of(2026, 12),
            months = emptyList(),
            expenses = emptyList(),
        ),
    )
}
