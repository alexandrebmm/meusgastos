package com.bruthi.aleworld.meusgastos.feature.add

import com.bruthi.aleworld.meusgastos.domain.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.domain.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate

data class AddExpenseUiState(
    val date: LocalDate = LocalDate.now(),
    val amountText: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.ACTIVOBANK,
    val category: ExpenseCategory? = null,
    val place: String = "",
    val description: String = "",
    val isSaving: Boolean = false,
) {
    /** Valor digitado convertido para [BigDecimal], ou `null` se estiver vazio/inválido/não positivo. */
    val parsedAmount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /**
     * Data e Forma sempre têm um valor (a primeira via seletor de data, que não permite
     * ficar vazio; a segunda com "ActivoBank" pré-selecionado) - só Valor, Área, Local e
     * Descrição realmente precisam ser preenchidos pelo usuário.
     */
    val isSaveEnabled: Boolean
        get() = !isSaving &&
            parsedAmount != null &&
            category != null &&
            place.isNotBlank() &&
            description.isNotBlank()
}

sealed interface AddExpenseEvent {
    data object Saved : AddExpenseEvent
}
