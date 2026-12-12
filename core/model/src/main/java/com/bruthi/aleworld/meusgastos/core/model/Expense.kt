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
    /** Com [requiresReimbursement]: quanto a pessoa deve devolver. */
    val reimbursementAmount: BigDecimal? = null,
    /**
     * true enquanto o gasto (ou a edição dele) ainda não foi enviado à planilha. Só vale
     * para os gastos lidos do celular; um gasto novo ainda nem foi gravado.
     */
    val isPendingSync: Boolean = false,
)
