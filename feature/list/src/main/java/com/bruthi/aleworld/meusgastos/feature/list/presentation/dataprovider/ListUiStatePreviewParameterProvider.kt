package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.ExpenseFilter
import com.bruthi.aleworld.meusgastos.feature.list.presentation.ListUiState
import java.time.YearMonth

/**
 * Mês com gastos, sincronizando, com falha na sincronização, com filtro aplicado, com o popup de filtro aberto,
 * filtro sem resultados, "Ver ressarcimentos", valores ocultos e nenhum gasto no celular
 * (menu vazio).
 */
class ListUiStatePreviewParameterProvider : PreviewParameterProvider<ListUiState> {
    override val values: Sequence<ListUiState> = sequenceOf(
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11), YearMonth.of(2026, 9)),
            expenses = SampleExpenses.all,
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            isSyncing = true,
            syncStatus = SyncStatus(pendingCount = 1, state = SyncState.RUNNING),
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            syncStatus = SyncStatus(
                pendingCount = 2,
                state = SyncState.FAILED,
                error = AppError.NoConnection,
            ),
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            filter = ExpenseFilter(categories = setOf(DefaultCategories.LEISURE.name)),
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            filterDialog = ExpenseFilter(
                paymentMethods = setOf(DefaultPaymentMethods.REVOLUT.name),
                categories = setOf(DefaultCategories.FOOD.name, DefaultCategories.LEISURE.name),
            ),
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            filter = ExpenseFilter(categories = setOf(DefaultCategories.TRAVEL.name)),
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            filter = ExpenseFilter(showReimbursements = true),
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = listOf(YearMonth.of(2026, 12)),
            expenses = SampleExpenses.all,
            filter = ExpenseFilter(categories = setOf(DefaultCategories.LEISURE.name)),
            hideAmounts = true,
        ),
        ListUiState(
            categories = DefaultCategories.all,
            paymentMethods = DefaultPaymentMethods.all,
            selectedMonth = YearMonth.of(2026, 12),
            months = emptyList(),
            expenses = emptyList(),
        ),
    )
}
