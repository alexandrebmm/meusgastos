package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.REIMBURSEMENT_PAYMENT_METHODS
import com.bruthi.aleworld.meusgastos.core.model.acceptsReimbursement
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Popup de detalhes de um gasto. Para uma linha de ressarcimento ainda sem valor
 * ([isPendingReimbursement]), também guarda o Valor ([amountText], ex.: "1234,56") e a
 * Forma escolhidos para marcá-la como ressarcida.
 */
data class ExpenseDetailState(
    val expense: Expense,
    val amountText: String = "",
    val paymentMethod: PaymentMethod? = null,
    /** true enquanto o ressarcimento está sendo gravado (planilha e celular). */
    val isSaving: Boolean = false,
    /** Falha ao gravar; some ao editar Valor ou Forma. */
    val errorMessage: String? = null,
    /**
     * Sugestão de valor (metade do gasto anterior), exibida só como placeholder: não conta
     * como valor digitado.
     */
    val suggestedAmount: BigDecimal? = null,
) {
    /** Linha de ressarcimento: ainda sem valor. */
    val isPendingReimbursement: Boolean get() = expense.amount == null

    /** Valor digitado, se for maior que zero. */
    val amount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /**
     * "Ressarcido" só fica ativo com Valor e Forma preenchidos, e a Forma tem de ser uma das
     * aceitas para ressarcimento ([REIMBURSEMENT_PAYMENT_METHODS]).
     */
    val canSettle: Boolean
        get() = isPendingReimbursement &&
            amount != null &&
            paymentMethod?.acceptsReimbursement == true &&
            !isSaving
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
