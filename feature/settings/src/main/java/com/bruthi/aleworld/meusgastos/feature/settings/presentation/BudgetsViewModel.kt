package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget.ObserveBudgetProgressUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.budget.SetBudgetUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.RoundingMode
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * "Orçamentos": um limite mensal opcional por Área, com o quanto já foi gasto no mês atual.
 * Tocar numa Área abre o popup para definir, mudar ou remover o limite.
 */
@HiltViewModel
class BudgetsViewModel @Inject constructor(
    observeCategories: ObserveCategoriesUseCase,
    observeBudgetProgress: ObserveBudgetProgressUseCase,
    private val setBudget: SetBudgetUseCase,
    observeHideAmounts: ObserveHideAmountsUseCase,
    private val setHideAmounts: SetHideAmountsUseCase,
) : ViewModel() {

    private val month = YearMonth.now()
    private val dialog = MutableStateFlow<BudgetDialogState?>(null)

    val uiState: StateFlow<BudgetsUiState> = combine(
        observeCategories(),
        observeBudgetProgress(month),
        observeHideAmounts(),
        dialog,
    ) { categories, progress, hideAmounts, currentDialog ->
        BudgetsUiState(
            month = month,
            items = categories.map { category ->
                BudgetItem(category, progress.firstOrNull { it.category.name == category.name })
            },
            hideAmounts = hideAmounts,
            dialog = currentDialog,
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetsUiState(month = month))

    fun onItemClick(category: ExpenseCategory) {
        val current = uiState.value.items.firstOrNull { it.category == category }?.progress
        dialog.value = BudgetDialogState(
            category = category,
            amountText = current?.monthlyLimit
                ?.setScale(2, RoundingMode.HALF_UP)
                ?.toPlainString()
                ?.replace('.', ',')
                .orEmpty(),
            hasBudget = current != null,
        )
    }

    fun onDialogAmountChange(text: String) {
        dialog.update { it?.copy(amountText = text) }
    }

    fun onDialogDismiss() {
        dialog.value = null
    }

    /** "Salvar": grava o limite (vazio ou zero remove). */
    fun onDialogSave() {
        val state = dialog.value ?: return
        dialog.value = null
        viewModelScope.launch { setBudget(state.category.name, state.amount) }
    }

    fun onDialogRemove() {
        val state = dialog.value ?: return
        dialog.value = null
        viewModelScope.launch { setBudget(state.category.name, null) }
    }

    /** Botão de olho: o mesmo "Ocultar valores" das Configurações. */
    fun onHideAmountsToggle() {
        val hide = !uiState.value.hideAmounts
        viewModelScope.launch { setHideAmounts(hide) }
    }
}
