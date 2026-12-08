package com.bruthi.aleworld.meusgastos.core.model

import java.math.BigDecimal
import java.time.LocalDate

data class Expense(
    val id: Long = 0L,
    val date: LocalDate,
    val amount: BigDecimal?,
    val paymentMethod: PaymentMethod?,
    val category: ExpenseCategory,
    val place: String,
    val description: String,
    val requiresReimbursement: Boolean,
    val reimbursementPerson: String?,
)
