package com.bruthi.aleworld.meusgastos.feature.list.domain.usecase

import com.bruthi.aleworld.meusgastos.core.model.Expense
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

/**
 * Sugestão de valor para um ressarcimento ainda sem valor: metade do gasto anterior (ver
 * [suggestedReimbursement]). Exibida só como placeholder no popup de detalhes.
 */
class SuggestReimbursementAmountUseCase @Inject constructor() {
    operator fun invoke(expenses: List<Expense>, expense: Expense): BigDecimal? =
        suggestedReimbursement(expenses, expense)
}

/**
 * Metade do valor do gasto imediatamente anterior a [expense] em [expenses] (a lista do
 * mês, na ordem da tela). Null se não houver anterior ou se ele também não tiver valor.
 */
fun suggestedReimbursement(expenses: List<Expense>, expense: Expense): BigDecimal? {
    val index = expenses.indexOfFirst { it.id == expense.id }
    if (index <= 0) return null
    return expenses[index - 1].amount?.divide(BigDecimal(2), 2, RoundingMode.HALF_UP)
}
