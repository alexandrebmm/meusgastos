package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget.ObserveBudgetProgressUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.MonthSummary
import com.bruthi.aleworld.meusgastos.feature.details.domain.usecase.ObserveMonthSummaryUseCase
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
    observeMonthSummary: ObserveMonthSummaryUseCase,
    observeHideAmounts: ObserveHideAmountsUseCase,
    private val setHideAmounts: SetHideAmountsUseCase,
    observeBudgetProgress: ObserveBudgetProgressUseCase,
) : ViewModel() {

    private val month = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<MonthSummaryUiState> = month
        .filterNotNull()
        .flatMapLatest { selected ->
            combine(
                observeMonthSummary(selected),
                observeHideAmounts(),
                observeBudgetProgress(selected),
            ) { summary, hideAmounts, budgets ->
                MonthSummaryUiState(summary = summary, hideAmounts = hideAmounts, budgets = budgets)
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
        viewModelScope.launch { setHideAmounts(hide) }
    }
}
