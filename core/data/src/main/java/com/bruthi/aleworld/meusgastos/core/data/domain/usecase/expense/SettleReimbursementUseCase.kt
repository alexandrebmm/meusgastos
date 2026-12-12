package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.expense

import com.bruthi.aleworld.meusgastos.core.data.domain.model.SettleReimbursementResult
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import javax.inject.Inject

/** Marca uma linha de ressarcimento como ressarcida, com o valor e a Forma informados. */
class SettleReimbursementUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke(
        expenseId: Long,
        amount: BigDecimal,
        paymentMethod: PaymentMethod,
    ): SettleReimbursementResult =
        repository.settleReimbursement(expenseId, amount, paymentMethod)
}
