package com.bruthi.aleworld.meusgastos.feature.details.presentation

import com.bruthi.aleworld.meusgastos.core.model.MonthlyTotal
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import java.time.YearMonth

/** Estado da tela "Detalhes". */
data class DetailsUiState(
    /**
     * Total de cada mês, do mais recente para o mais antigo: os do celular e as abas da
     * planilha que não estão no celular.
     */
    val monthlyTotals: List<MonthlyTotal> = emptyList(),
    /** "Ocultar valores" (Configurações): valores exibidos como "€ •,••". */
    val hideAmounts: Boolean = false,
    /** Meses cujo total (célula B1) está sendo trazido da planilha. */
    val syncingMonths: Set<YearMonth> = emptySet(),
    /** Erro a exibir (snackbar); null sem erro. */
    val message: UiText? = null,
    /** Quem deve ressarcimentos pendentes (cartão "A receber"); vazio sem pendências. */
    val pendingDebts: List<PersonDebt> = emptyList(),
    /** Popup "Cobrar" (confirmar os valores antes de enviar); null fechado. */
    val chargeDialog: ChargeDialogState? = null,
    /** true até o Room responder, para não piscar o aviso de "nenhum gasto". */
    val isLoading: Boolean = true,
    /** Mês atual: só os meses anteriores a ele podem ser finalizados. */
    val currentMonth: YearMonth = YearMonth.now(),
    /** Popup "Finalizar <mês>?" (confirmação); null fechado. */
    val closeMonthConfirmation: YearMonth? = null,
)

/**
 * true se [monthlyTotal] pode ser finalizado ("Finalizar"): é de um mês anterior ao atual,
 * está no celular e ainda não foi encerrado. As demais condições (nada esperando envio,
 * sem ressarcimentos pendentes) são conferidas ao tocar.
 */
fun DetailsUiState.canClose(monthlyTotal: MonthlyTotal): Boolean =
    monthlyTotal.month < currentMonth && monthlyTotal.isOnDevice && !monthlyTotal.isClosed

sealed interface DetailsEvent {
    /** Valores confirmados: abrir o WhatsApp com [message]. */
    data class SendCharge(val message: UiText) : DetailsEvent
}
