package com.bruthi.aleworld.meusgastos.feature.add.domain.repository

import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Gastos recorrentes (renda, internet, ginásio...), guardados só no celular. */
interface RecurringExpenseRepository {

    /** Todos, pelo dia do mês. */
    fun observeRecurringExpenses(): Flow<List<RecurringExpense>>

    suspend fun getRecurringExpense(id: Long): RecurringExpense?

    /**
     * Grava (novo se [RecurringExpense.id] for 0) e confere na hora se já é o dia dele.
     * Um novo cujo dia já passou neste mês só começa no mês que vem (ver
     * `firstHandledMonth`).
     */
    suspend fun saveRecurringExpense(recurringExpense: RecurringExpense)

    suspend fun deleteRecurringExpense(id: Long)

    /**
     * Trata os que vencem em [today] (ver `isDue`): os automáticos viram gastos (gravados e
     * enviados à planilha como os outros) e todos ficam marcados como tratados neste mês.
     * Devolve os tratados, para o app avisar com notificações.
     */
    suspend fun processDue(today: LocalDate = LocalDate.now()): List<RecurringExpense>
}
