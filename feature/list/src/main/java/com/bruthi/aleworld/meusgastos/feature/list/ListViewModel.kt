package com.bruthi.aleworld.meusgastos.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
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
import kotlinx.coroutines.flow.update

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

    /** Filtro aplicado; vale para todos os meses enquanto a tela estiver aberta. */
    private val filter = MutableStateFlow(ExpenseFilter())

    /** Rascunho do popup de filtro: só vira [filter] ao tocar em "Aplicar". */
    private val filterDialog = MutableStateFlow<ExpenseFilter?>(null)

    private val filterState = combine(filter, filterDialog, ::Pair)

    private val selectedMonth = combine(userSelection, monthsWithExpenses) { selection, months ->
        resolveSelectedMonth(selection, months)
    }.distinctUntilChanged()

    val uiState: StateFlow<ListUiState> = combine(
        selectedMonth,
        monthsWithExpenses,
        selectedMonth.flatMapLatest { expenseRepository.observeExpenses(it) },
        expenseRepository.isSyncing,
        filterState,
    ) { month, months, expenses, syncing, (appliedFilter, dialog) ->
        ListUiState(
            selectedMonth = month,
            months = months,
            expenses = expenses,
            isSyncing = syncing,
            filter = appliedFilter,
            filterDialog = dialog,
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

    // region Filtro

    /** Abre o popup com o filtro atual. */
    fun onFilterClick() {
        filterDialog.value = filter.value
    }

    fun onFilterPaymentMethodToggle(paymentMethod: PaymentMethod) {
        filterDialog.update { it?.toggle(paymentMethod) }
    }

    fun onFilterCategoryToggle(category: ExpenseCategory) {
        filterDialog.update { it?.toggle(category) }
    }

    /** "Limpar": desmarca tudo no popup (ainda precisa de "Aplicar"). */
    fun onFilterClear() {
        filterDialog.update { it?.let { ExpenseFilter() } }
    }

    fun onFilterDismiss() {
        filterDialog.value = null
    }

    fun onFilterApply() {
        filterDialog.value?.let { filter.value = it }
        filterDialog.value = null
    }

    // endregion

    fun onMonthSelected(month: YearMonth) {
        if (month == userSelection.value) return
        userSelection.value = month
        expenseRepository.requestSync(month)
    }
}
