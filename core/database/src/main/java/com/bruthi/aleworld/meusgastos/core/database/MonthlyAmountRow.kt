package com.bruthi.aleworld.meusgastos.core.database

/**
 * Valor de um gasto e o mês ("yyyy-MM") em que ele conta (ver
 * [ExpenseDao.observeMonthlyAmounts]). [amount] fica como texto, igual a
 * [ExpenseEntity.amount], para a soma ser feita sem perda de precisão.
 */
data class MonthlyAmountRow(
    val month: String,
    val amount: String?,
)
