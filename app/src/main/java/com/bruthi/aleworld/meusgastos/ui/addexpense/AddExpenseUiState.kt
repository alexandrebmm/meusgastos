package com.bruthi.aleworld.meusgastos.ui.addexpense

import com.bruthi.aleworld.meusgastos.domain.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.domain.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate

data class AddExpenseUiState(
    val date: LocalDate = LocalDate.now(),
    val amountText: String = "",
    val paymentMethod: PaymentMethod? = PaymentMethod.ACTIVOBANK,
    val category: ExpenseCategory? = null,
    val place: String = "",
    val description: String = "",
    val amountError: String? = null,
    val paymentMethodError: String? = null,
    val categoryError: String? = null,
    val isSaving: Boolean = false,
) {
    /** true só quando todos os campos estão preenchidos; controla o botão "Salvar". */
    val isFormValid: Boolean
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.let { it > BigDecimal.ZERO } == true &&
            paymentMethod != null &&
            category != null &&
            place.isNotBlank() &&
            description.isNotBlank()
}

sealed interface AddExpenseEvent {
    data object Saved : AddExpenseEvent
}
