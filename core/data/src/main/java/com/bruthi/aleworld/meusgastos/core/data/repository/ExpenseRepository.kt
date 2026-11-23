package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.Expense

interface ExpenseRepository {
    /**
     * Persiste a despesa localmente (fonte única de verdade) e agenda a
     * sincronização com o Google Sheets em segundo plano. Retorna assim que
     * a gravação local termina — nunca espera pela rede.
     */
    suspend fun addExpense(expense: Expense)
}
