package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal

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
) {
    /** Linha de ressarcimento: ainda sem valor. */
    val isPendingReimbursement: Boolean get() = expense.amount == null

    /** Valor digitado, se for maior que zero. */
    val amount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /** "Ressarcido" só fica ativo com Valor e Forma preenchidos. */
    val canSettle: Boolean
        get() = isPendingReimbursement && amount != null && paymentMethod != null && !isSaving
}
