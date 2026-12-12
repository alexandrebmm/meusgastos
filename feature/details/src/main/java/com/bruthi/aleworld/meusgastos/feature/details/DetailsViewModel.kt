package com.bruthi.aleworld.meusgastos.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ReimbursementRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
 * Resumo mês a mês e, no topo, quem deve ressarcimentos ("A receber"). Os meses com gastos no celular vêm do Room (offline-first); as abas
 * da planilha que não estão no celular aparecem com o botão "Sincronizar", que traz só o
 * total delas (célula B1).
 *
 * Ao abrir a tela, pede a sincronização do mês atual e atualiza a lista de abas da
 * planilha. Sem internet, essa atualização falha em silêncio: a tela continua com a
 * última lista conhecida.
 */
@HiltViewModel
class DetailsViewModel @Inject constructor(
    expenseRepository: ExpenseRepository,
    private val monthlyTotalRepository: MonthlyTotalRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    reimbursementRepository: ReimbursementRepository,
) : ViewModel() {

    private val syncingMonths = MutableStateFlow<Set<YearMonth>>(emptySet())

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetailsUiState> = combine(
        monthlyTotalRepository.observeMonthlyTotals(),
        userPreferencesRepository.hideAmounts,
        syncingMonths,
        message,
        reimbursementRepository.observePendingDebts(),
    ) { monthlyTotals, hideAmounts, syncing, currentMessage, pendingDebts ->
        DetailsUiState(
            monthlyTotals = monthlyTotals,
            hideAmounts = hideAmounts,
            syncingMonths = syncing,
            message = currentMessage,
            pendingDebts = pendingDebts,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailsUiState(),
    )

    init {
        expenseRepository.requestSync()
        viewModelScope.launch { monthlyTotalRepository.refreshSheetMonths() }
    }

    /** Botão de olho da barra superior: o mesmo "Ocultar valores" das Configurações. */
    fun onHideAmountsToggle() {
        val hide = !uiState.value.hideAmounts
        viewModelScope.launch { userPreferencesRepository.setHideAmounts(hide) }
    }

    /** "Sincronizar" de um mês que só está na planilha: traz o total (célula B1) dele. */
    fun onSyncMonthClick(month: YearMonth) {
        if (month in syncingMonths.value) return
        syncingMonths.update { it + month }
        viewModelScope.launch {
            val result = monthlyTotalRepository.syncSheetTotal(month)
            syncingMonths.update { it - month }
            if (result is SheetReadResult.Failure) message.value = result.message
        }
    }

    /** A snackbar já exibiu [DetailsUiState.message]. */
    fun onMessageShown() {
        message.value = null
    }
}
