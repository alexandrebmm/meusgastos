package com.bruthi.aleworld.meusgastos.feature.list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SettleReimbursementResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.category.ObserveCategoriesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.DiscardFailedSyncUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.ObserveExpensesUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.ObserveSyncStatusUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.RequestSyncUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.RetryFailedSyncUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.SettleReimbursementUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal.RefreshSheetMonthsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.ExpenseFilter
import com.bruthi.aleworld.meusgastos.feature.list.domain.usecase.ObserveAvailableMonthsUseCase
import com.bruthi.aleworld.meusgastos.feature.list.domain.usecase.SuggestReimbursementAmountUseCase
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
import kotlinx.coroutines.launch

/**
 * Mostra os gastos do mês escolhido a partir do Room (offline-first). O menu lista os
 * meses com gastos no celular e as abas de mês da planilha que ainda não estão nele (as
 * mesmas da tela "Detalhes"). Ao abrir a tela, pede a sincronização do mês atual e
 * atualiza a lista de abas; a cada mês escolhido, a sincronização daquele mês. Quando
 * houver internet, a aba inteira da planilha é baixada e a lista se atualiza sozinha.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ListViewModel @Inject constructor(
    private val observeExpenses: ObserveExpensesUseCase,
    observeSyncStatus: ObserveSyncStatusUseCase,
    private val requestSync: RequestSyncUseCase,
    private val settleReimbursement: SettleReimbursementUseCase,
    private val retryFailedSync: RetryFailedSyncUseCase,
    private val discardFailedSync: DiscardFailedSyncUseCase,
    observeAvailableMonths: ObserveAvailableMonthsUseCase,
    private val refreshSheetMonths: RefreshSheetMonthsUseCase,
    observeHideAmounts: ObserveHideAmountsUseCase,
    private val setHideAmounts: SetHideAmountsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    observePaymentMethods: ObservePaymentMethodsUseCase,
    private val suggestReimbursementAmount: SuggestReimbursementAmountUseCase,
) : ViewModel() {

    /** Mês escolhido no menu; null até o usuário escolher. */
    private val userSelection = MutableStateFlow<YearMonth?>(null)

    /** Meses do menu, do mais recente para o mais antigo: os do celular e os da planilha. */
    private val monthsWithExpenses = observeAvailableMonths()

    /** Filtro aplicado; vale para todos os meses enquanto a tela estiver aberta. */
    private val filter = MutableStateFlow(ExpenseFilter())

    /** Rascunho do popup de filtro: só vira [filter] ao tocar em "Aplicar". */
    private val filterDialog = MutableStateFlow<ExpenseFilter?>(null)

    /** Popup de detalhes do gasto tocado. */
    private val detail = MutableStateFlow<ExpenseDetailState?>(null)

    private val dialogState = combine(filter, filterDialog, detail, ::Triple)

    /**
     * Filtro, popups, "Ocultar valores", as Áreas e as Formas juntos (o combine aceita no
     * máximo 5 fluxos).
     */
    private val screenState = combine(
        dialogState,
        observeHideAmounts(),
        observeCategories(),
        observePaymentMethods(),
    ) { dialogs, hideAmounts, categories, paymentMethods ->
        ScreenState(dialogs, hideAmounts, categories, paymentMethods)
    }

    /** Agrupa o que vem de [screenState] para caber no combine principal. */
    private data class ScreenState(
        val dialogs: Triple<ExpenseFilter, ExpenseFilter?, ExpenseDetailState?>,
        val hideAmounts: Boolean,
        val categories: List<ExpenseCategory>,
        val paymentMethods: List<PaymentMethod>,
    )

    private val selectedMonth = combine(userSelection, monthsWithExpenses) { selection, months ->
        resolveSelectedMonth(selection, months)
    }.distinctUntilChanged()

    val uiState: StateFlow<ListUiState> = combine(
        selectedMonth,
        monthsWithExpenses,
        selectedMonth.flatMapLatest { observeExpenses(it) },
        observeSyncStatus(),
        screenState,
    ) { month, months, expenses, syncStatus, (dialogs, hideAmounts, categories, paymentMethods) ->
        val (appliedFilter, dialog, detailState) = dialogs
        ListUiState(
            selectedMonth = month,
            months = months,
            expenses = expenses,
            isSyncing = syncStatus.state == SyncState.RUNNING,
            syncStatus = syncStatus,
            filter = appliedFilter,
            filterDialog = dialog,
            detail = detailState,
            hideAmounts = hideAmounts,
            categories = categories,
            paymentMethods = paymentMethods,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListUiState(),
    )

    init {
        requestSync(YearMonth.now())
        // Sem internet, falha em silêncio: o menu fica com a última lista conhecida.
        viewModelScope.launch { refreshSheetMonths() }
    }

    /** Botão de olho da barra superior: liga/desliga "Ocultar valores" (o mesmo das Configurações). */
    fun onHideAmountsToggle() {
        val hide = !uiState.value.hideAmounts
        viewModelScope.launch { setHideAmounts(hide) }
    }

    /** Botão de sincronizar da barra superior: atualiza o mês exibido. */
    fun onSyncClick() {
        requestSync(uiState.value.selectedMonth)
    }

    /** "Tentar agora" no aviso de alterações recusadas: voltam para a fila de envio. */
    fun onRetryRejectedClick() {
        viewModelScope.launch { retryFailedSync() }
    }

    /** "Descartar" no aviso de alterações recusadas. */
    fun onDiscardRejectedClick() {
        viewModelScope.launch { discardFailedSync() }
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

    fun onFilterShowReimbursementsToggle() {
        filterDialog.update { it?.toggleShowReimbursements() }
    }

    /** "Limpar": desmarca tudo no popup (ainda precisa de "Aplicar"). */
    fun onFilterClear() {
        filterDialog.update { it?.let { ExpenseFilter() } }
        onFilterApply()
    }

    fun onFilterDismiss() {
        filterDialog.value = null
    }

    fun onFilterApply() {
        filterDialog.value?.let { filter.value = it }
        filterDialog.value = null
    }

    // endregion

    // region Detalhes e ressarcimento

    /** Num ressarcimento, sugere (como placeholder) metade do valor do gasto anterior. */
    fun onExpenseClick(expense: Expense) {
        detail.value = ExpenseDetailState(
            expense = expense,
            suggestedAmount = if (expense.amount == null) {
                suggestReimbursementAmount(uiState.value.expenses, expense)
            } else {
                null
            },
        )
    }

    fun onDetailAmountChange(text: String) {
        detail.update { it?.copy(amountText = text, errorMessage = null) }
    }

    fun onDetailPaymentMethodChange(paymentMethod: PaymentMethod) {
        detail.update { it?.copy(paymentMethod = paymentMethod, errorMessage = null) }
    }

    /** "Fechar" ou "Cancelar": só fecha o popup. */
    fun onDetailDismiss() {
        detail.value = null
    }

    /**
     * "Ressarcido": grava Valor e Forma no celular na hora (offline-first); se a linha já
     * estava na planilha, a mudança vai para lá pela fila de envio. Só não fecha o popup se
     * o gasto não existir mais no celular.
     */
    fun onSettleReimbursement() {
        val state = detail.value ?: return
        val amount = state.amount ?: return
        val paymentMethod = state.paymentMethod ?: return
        if (!state.canSettle) return
        detail.update { it?.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = settleReimbursement(state.expense.id, amount, paymentMethod)
            when (result) {
                SettleReimbursementResult.Success -> detail.value = null
                is SettleReimbursementResult.Failure -> detail.update {
                    it?.copy(isSaving = false, errorMessage = result.error.toUiText())
                }
            }
        }
    }

    // endregion

    /**
     * Mês escolhido no menu (ou tocado na tela "Detalhes"). Sempre pede a sincronização
     * dele: num mês que só está na planilha, é ela que baixa a aba inteira para o celular.
     */
    fun onMonthSelected(month: YearMonth) {
        userSelection.value = month
        requestSync(month)
    }
}
