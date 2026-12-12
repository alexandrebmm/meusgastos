package com.bruthi.aleworld.meusgastos.feature.add.domain.repository

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pedido para abrir "Adicionar" preenchido com um gasto recorrente: a Activity registra ao
 * receber o toque na notificação de lembrete, e a tela de adicionar preenche e consome.
 */
@Singleton
class RecurringPrefillRequests @Inject constructor() {

    private val _pending = MutableStateFlow<Long?>(null)

    /** Id do gasto recorrente a preencher, ou null. */
    val pending: StateFlow<Long?> = _pending.asStateFlow()

    fun request(recurringExpenseId: Long) {
        _pending.value = recurringExpenseId
    }

    /** Já preenchido: some o pedido (se ainda for o mesmo). */
    fun consume(recurringExpenseId: Long) {
        _pending.compareAndSet(recurringExpenseId, null)
    }

    companion object {
        /** Extra do Intent da notificação de lembrete: o id do gasto recorrente. */
        const val EXTRA_RECURRING_EXPENSE_ID = "com.bruthi.aleworld.meusgastos.RECURRING_EXPENSE_ID"
    }
}
