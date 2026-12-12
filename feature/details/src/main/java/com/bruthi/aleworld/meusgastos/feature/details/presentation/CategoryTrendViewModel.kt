package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.unknownCategory
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.CategoryTrend
import com.bruthi.aleworld.meusgastos.feature.details.domain.usecase.ObserveCategoryTrendUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Períodos que o usuário pode escolher, em meses. */
val TrendPeriods = listOf(6, 12)

/**
 * Estado da tela "Evolução por Área". [trend] null enquanto carrega (ou sem nenhuma Área);
 * [category] é a Área escolhida.
 */
data class CategoryTrendUiState(
    val categories: List<ExpenseCategory> = emptyList(),
    val category: ExpenseCategory? = null,
    val monthCount: Int = TrendPeriods.first(),
    val trend: CategoryTrend? = null,
    val hideAmounts: Boolean = false,
    val isLoading: Boolean = true,
)

/**
 * "Evolução por Área" ([start]): o gasto mês a mês de uma Área nos últimos 6 ou 12 meses
 * (até o mês atual), a partir dos gastos do celular, com a tendência e o orçamento.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoryTrendViewModel @Inject constructor(
    observeCategories: ObserveCategoriesUseCase,
    private val observeCategoryTrend: ObserveCategoryTrendUseCase,
    observeHideAmounts: ObserveHideAmountsUseCase,
    private val setHideAmounts: SetHideAmountsUseCase,
) : ViewModel() {

    private var started = false
    private val selectedName = MutableStateFlow<String?>(null)
    private val monthCount = MutableStateFlow(TrendPeriods.first())

    val uiState: StateFlow<CategoryTrendUiState> = combine(
        observeCategories(),
        selectedName,
        monthCount,
        observeHideAmounts(),
    ) { categories, name, count, hideAmounts ->
        val category = name?.let { selected ->
            categories.firstOrNull { it.name.equals(selected, ignoreCase = true) } ?: unknownCategory(selected)
        } ?: categories.firstOrNull()
        CategoryTrendUiState(
            categories = categories,
            category = category,
            monthCount = count,
            hideAmounts = hideAmounts,
        )
    }.flatMapLatest { state ->
        val category = state.category ?: return@flatMapLatest flowOf(state.copy(isLoading = false))
        observeCategoryTrend(category, YearMonth.now(), state.monthCount)
            .map { trend -> state.copy(trend = trend, isLoading = false) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryTrendUiState(),
    )

    /**
     * Área inicial ([categoryName], ex.: a tocada no "Resumo do mês"); null escolhe a
     * primeira da lista. Só vale na primeira vez, para não desfazer a escolha do usuário
     * quando a tela é recriada.
     */
    fun start(categoryName: String?) {
        if (started) return
        started = true
        selectedName.value = categoryName
    }

    fun onCategorySelected(category: ExpenseCategory) {
        selectedName.value = category.name
    }

    fun onMonthCountSelected(count: Int) {
        monthCount.value = count
    }

    /** Botão de olho: o mesmo "Ocultar valores" das Configurações. */
    fun onHideAmountsToggle() {
        val hide = !uiState.value.hideAmounts
        viewModelScope.launch { setHideAmounts(hide) }
    }
}
