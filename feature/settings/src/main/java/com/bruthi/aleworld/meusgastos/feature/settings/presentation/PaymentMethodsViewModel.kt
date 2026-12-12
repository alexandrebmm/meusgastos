package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.AddPaymentMethodUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.ObservePaymentMethodsUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.paymentmethod.RemovePaymentMethodUseCase
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Tela "Formas": a lista das Formas, a remoção (arrastar + confirmar) e o popup "Nova
 * Forma" (com as regras de ressarcimento). Adicionar e remover gravam primeiro na
 * planilha (aba Configurações, colunas F a J), por isso precisam de internet.
 */
@HiltViewModel
class PaymentMethodsViewModel @Inject constructor(
    observePaymentMethods: ObservePaymentMethodsUseCase,
    addPaymentMethod: AddPaymentMethodUseCase,
    removePaymentMethod: RemovePaymentMethodUseCase,
) : ViewModel() {

    private val editor = ColoredListEditor(
        scope = viewModelScope,
        kind = ColoredListKind.PAYMENT_METHODS,
        showsReimbursementOptions = true,
        currentNames = { uiState.value.items.map { it.name } },
        add = { state ->
            addPaymentMethod(
                PaymentMethod(
                    name = state.name.trim(),
                    backgroundColor = state.backgroundColor ?: 0L,
                    contentColor = state.effectiveContentColor ?: 0L,
                    acceptsReimbursement = state.acceptsReimbursement,
                    hidesReimbursement = state.hidesReimbursement,
                ),
            )
        },
        remove = { name -> removePaymentMethod(name) },
        isFullScreen = true,
    )

    /** Ações da tela. */
    val actions: ColoredListActions get() = editor.actions

    val uiState: StateFlow<ColoredListUiState> = combine(
        observePaymentMethods(),
        editor.dialogs,
    ) { paymentMethods, (listState, addDialog) ->
        ColoredListUiState(
            items = paymentMethods.map { it.toColoredItem() },
            listState = listState ?: ColoredItemsDialogState(),
            addDialog = addDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ColoredListUiState(),
    )
}
