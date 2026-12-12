package com.bruthi.aleworld.meusgastos.feature.add.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.RecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.RecurringExpense
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Estado da lista de gastos recorrentes; null enquanto carrega. */
data class RecurringExpensesUiState(
    val items: List<RecurringExpense>? = null,
)

@HiltViewModel
class RecurringExpensesViewModel @Inject constructor(
    repository: RecurringExpenseRepository,
) : ViewModel() {

    val uiState: StateFlow<RecurringExpensesUiState> = repository.observeRecurringExpenses()
        .map { RecurringExpensesUiState(items = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecurringExpensesUiState())
}
