package com.bruthi.aleworld.meusgastos.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/**
 * Mostra os gastos do mês escolhido a partir do Room (offline-first). O menu só lista os
 * meses que já têm gastos no celular. Ao abrir a tela, pede a sincronização do mês atual;
 * a cada troca de mês, a daquele mês. Quando houver internet, a aba da planilha é lida e a
 * lista se atualiza sozinha.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ListViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) : ViewModel() {

    /** Mês escolhido no menu; null até o usuário escolher. */
    private val userSelection = MutableStateFlow<YearMonth?>(null)

    private val monthsWithExpenses = expenseRepository.observeMonthsWithExpenses()

    private val selectedMonth = combine(userSelection, monthsWithExpenses) { selection, months ->
        resolveSelectedMonth(selection, months)
    }.distinctUntilChanged()

    val uiState: StateFlow<ListUiState> = combine(
        selectedMonth,
        monthsWithExpenses,
        selectedMonth.flatMapLatest { expenseRepository.observeExpenses(it) },
        expenseRepository.isSyncing,
    ) { month, months, expenses, syncing ->
        ListUiState(
            selectedMonth = month,
            months = months,
            expenses = expenses,
            isSyncing = syncing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListUiState(),
    )

    init {
        expenseRepository.requestSync(YearMonth.now())
    }

    /** Botão de sincronizar da barra superior: atualiza o mês exibido. */
    fun onSyncClick() {
        expenseRepository.requestSync(uiState.value.selectedMonth)
    }

    fun onMonthSelected(month: YearMonth) {
        if (month == userSelection.value) return
        userSelection.value = month
        expenseRepository.requestSync(month)
    }
}
