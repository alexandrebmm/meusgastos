package com.bruthi.aleworld.meusgastos.core.database

/**
 * Uma linha lida da planilha, na ordem da aba. [isReimbursement] marca as linhas de
 * ressarcimento, que são ligadas ao gasto original imediatamente acima delas.
 */
data class SyncedRow(
    val entity: ExpenseEntity,
    val isReimbursement: Boolean,
)
