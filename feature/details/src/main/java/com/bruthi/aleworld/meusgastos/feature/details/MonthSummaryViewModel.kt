package com.bruthi.aleworld.meusgastos.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Estado da tela "Resumo do mês"; [summary] null enquanto carrega. */
data class MonthSummaryUiState(
    val summary: MonthSummary? = null,
    val hideAmounts: Boolean = false,
    /** Áreas com orçamento e quanto já gastaram no mês. */
    val budgets: List<BudgetProgress> = emptyList(),
)

/**
 * "Resumo do mês" ([start]): totais por Área e por Forma, a partir dos gastos do celular, e
 * a comparação com o mês anterior. Se o mês anterior não estiver no celular, o total dele
 * vem da aba da planilha (quando já foi trazido em "Detalhes"), e a comparação por Área
 * fica indisponível.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MonthSummaryViewModel @Inject constructor(
    expenseRepository: ExpenseRepository,
    monthlyTotalRepository: MonthlyTotalRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    budgetRepository: BudgetRepository,
) : ViewModel() {

    private val month = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<MonthSummaryUiState> = month
        .filterNotNull()
        .flatMapLatest { selected ->
            val previous = selected.minusMonths(1)
            combine(
                expenseRepository.observeExpenses(selected),
                expenseRepository.observeExpenses(previous),
                monthlyTotalRepository.observeMonthlyTotals(),
                userPreferencesRepository.hideAmounts,
                budgetRepository.observeBudgetProgress(selected),
            ) { expenses, previousExpenses, monthlyTotals, hideAmounts, budgets ->
                MonthSummaryUiState(
                    summary = buildMonthSummary(
                        month = selected,
                        expenses = expenses,
                        previousExpenses = previousExpenses.takeIf { it.isNotEmpty() },
                        previousSheetTotal = monthlyTotals.firstOrNull { it.month == previous }?.total,
                    ),
                    hideAmounts = hideAmounts,
                    budgets = budgets,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MonthSummaryUiState(),
        )

    /** Mês a resumir; chamado sempre que a tela abre. */
    fun start(month: YearMonth) {
        this.month.value = month
    }

    /** Botão de olho: o mesmo "Ocultar valores" das Configurações. */
    fun onHideAmountsToggle() {
        val hide = !uiState.value.hideAmounts
        viewModelScope.launch { userPreferencesRepository.setHideAmounts(hide) }
    }
}
