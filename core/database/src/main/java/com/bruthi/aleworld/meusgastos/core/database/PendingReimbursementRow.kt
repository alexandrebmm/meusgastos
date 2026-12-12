package com.bruthi.aleworld.meusgastos.core.database

import java.time.LocalDate

/**
 * Linha sem valor (candidata a ressarcimento pendente) e, se houver, o gasto original a que
 * ela está ligada (ver [ExpenseDao.observeUnsettledRows]).
 */
data class PendingReimbursementRow(
    val id: Long,
    val place: String,
    val description: String,
    val date: LocalDate,
    val originalAmount: String?,
    val originalDate: LocalDate?,
    val originalPlace: String?,
)
