package com.bruthi.aleworld.meusgastos.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ReimbursementRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.model.PersonDebt
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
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
    private val reimbursementRepository: ReimbursementRepository,
) : ViewModel() {

    private val syncingMonths = MutableStateFlow<Set<YearMonth>>(emptySet())

    private val message = MutableStateFlow<String?>(null)

    private val chargeDialog = MutableStateFlow<ChargeDialogState?>(null)

    private val _events = Channel<DetailsEvent>(Channel.BUFFERED)
    val events: Flow<DetailsEvent> = _events.receiveAsFlow()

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
    }.combine(chargeDialog) { state, dialog -> state.copy(chargeDialog = dialog) }.stateIn(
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

    /** "Cobrar": abre o popup para confirmar quanto [debt] deve em cada ressarcimento. */
    fun onChargeClick(debt: PersonDebt) {
        chargeDialog.value = ChargeDialogState.from(debt)
    }

    fun onChargeAmountChange(id: Long, text: String) {
        chargeDialog.update { it?.copy(amountTexts = it.amountTexts + (id to text)) }
    }

    fun onChargeDismiss() {
        chargeDialog.value = null
    }

    /**
     * "Enviar pelo WhatsApp": grava os valores confirmados (o cartão passa a usá-los) e
     * pede para a tela abrir o WhatsApp com a mensagem.
     */
    fun onChargeConfirm() {
        val state = chargeDialog.value ?: return
        if (!state.isValid) return
        chargeDialog.value = null
        viewModelScope.launch {
            reimbursementRepository.setExpectedAmounts(state.confirmedAmounts())
            _events.send(DetailsEvent.SendCharge(debtReminderMessage(state.confirmedDebt())))
        }
    }

    /** A snackbar já exibiu [DetailsUiState.message]. */
    fun onMessageShown() {
        message.value = null
    }
}
