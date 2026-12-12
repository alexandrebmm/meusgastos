package com.bruthi.aleworld.meusgastos.feature.list.presentation

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.isPendingReimbursement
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
    val errorMessage: UiText? = null,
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
     * "Ressarcido" só fica ativo com Valor e Forma preenchidos, e a Forma tem de estar
     * marcada como "Aceita ressarcimento" nas Configurações ([PaymentMethod.acceptsReimbursement]).
     */
    val canSettle: Boolean
        get() = isPendingReimbursement &&
            amount != null &&
            paymentMethod?.acceptsReimbursement == true &&
            !isSaving
}
