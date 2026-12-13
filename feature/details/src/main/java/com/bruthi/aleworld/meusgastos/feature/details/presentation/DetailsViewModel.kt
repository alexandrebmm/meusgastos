package com.bruthi.aleworld.meusgastos.feature.details.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.model.CloseMonthResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SheetReadResult
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense.RequestSyncUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal.ObserveMonthlyTotalsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal.RefreshSheetMonthsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.monthlytotal.SyncSheetTotalUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.SetHideAmountsUseCase
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import com.bruthi.aleworld.meusgastos.feature.details.domain.usecase.CloseMonthUseCase
import com.bruthi.aleworld.meusgastos.feature.details.domain.usecase.ObservePendingDebtsUseCase
import com.bruthi.aleworld.meusgastos.feature.details.domain.usecase.SetExpectedReimbursementsUseCase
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
 * total delas (célula B1). Os meses anteriores ao atual que estão no celular podem ser
 * finalizados ("Finalizar"); os encerrados ficam só para consulta.
 *
 * Ao abrir a tela, pede a sincronização do mês atual e atualiza a lista de abas da
 * planilha. Sem internet, essa atualização falha em silêncio: a tela continua com a
 * última lista conhecida.
 */
@HiltViewModel
class DetailsViewModel @Inject constructor(
    requestSync: RequestSyncUseCase,
    observeMonthlyTotals: ObserveMonthlyTotalsUseCase,
    private val refreshSheetMonths: RefreshSheetMonthsUseCase,
    private val syncSheetTotal: SyncSheetTotalUseCase,
    observeHideAmounts: ObserveHideAmountsUseCase,
    private val setHideAmounts: SetHideAmountsUseCase,
    observePendingDebts: ObservePendingDebtsUseCase,
    private val setExpectedReimbursements: SetExpectedReimbursementsUseCase,
    private val closeMonth: CloseMonthUseCase,
) : ViewModel() {

    private val syncingMonths = MutableStateFlow<Set<YearMonth>>(emptySet())

    private val message = MutableStateFlow<UiText?>(null)

    private val chargeDialog = MutableStateFlow<ChargeDialogState?>(null)

    private val closeMonthConfirmation = MutableStateFlow<YearMonth?>(null)

    private val _events = Channel<DetailsEvent>(Channel.BUFFERED)
    val events: Flow<DetailsEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<DetailsUiState> = combine(
        observeMonthlyTotals(),
        observeHideAmounts(),
        syncingMonths,
        message,
        observePendingDebts(),
    ) { monthlyTotals, hideAmounts, syncing, currentMessage, pendingDebts ->
        DetailsUiState(
            monthlyTotals = monthlyTotals,
            hideAmounts = hideAmounts,
            syncingMonths = syncing,
            message = currentMessage,
            pendingDebts = pendingDebts,
            isLoading = false,
        )
    }.combine(chargeDialog) { state, dialog -> state.copy(chargeDialog = dialog) }
        .combine(closeMonthConfirmation) { state, month -> state.copy(closeMonthConfirmation = month) }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailsUiState(),
    )

    init {
        requestSync()
        viewModelScope.launch { refreshSheetMonths() }
    }

    /** Botão de olho da barra superior: o mesmo "Ocultar valores" das Configurações. */
    fun onHideAmountsToggle() {
        val hide = !uiState.value.hideAmounts
        viewModelScope.launch { setHideAmounts(hide) }
    }

    /** "Sincronizar" de um mês que só está na planilha: traz o total (célula B1) dele. */
    fun onSyncMonthClick(month: YearMonth) {
        if (month in syncingMonths.value) return
        syncingMonths.update { it + month }
        viewModelScope.launch {
            val result = syncSheetTotal(month)
            syncingMonths.update { it - month }
            if (result is SheetReadResult.Failure) message.value = result.error.toUiText()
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
            setExpectedReimbursements(state.confirmedAmounts())
            _events.send(DetailsEvent.SendCharge(debtReminderMessage(state.confirmedDebt())))
        }
    }

    /** "Finalizar": pede a confirmação antes de encerrar [month]. */
    fun onCloseMonthClick(month: YearMonth) {
        closeMonthConfirmation.value = month
    }

    fun onCloseMonthDismiss() {
        closeMonthConfirmation.value = null
    }

    /**
     * Confirmado: encerra o mês (offline-first; a planilha recebe a linha "encerrado" na
     * próxima sincronização). Se não der (ex.: ressarcimentos pendentes), mostra o motivo.
     */
    fun onCloseMonthConfirm() {
        val month = closeMonthConfirmation.value ?: return
        closeMonthConfirmation.value = null
        viewModelScope.launch {
            message.value = when (val result = closeMonth(month)) {
                CloseMonthResult.Success -> uiText(R.string.details_month_closed, month.toMonthYearLabel())
                is CloseMonthResult.Failure -> result.error.toUiText()
            }
        }
    }

    /** A snackbar já exibiu [DetailsUiState.message]. */
    fun onMessageShown() {
        message.value = null
    }
}
