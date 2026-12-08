package com.bruthi.aleworld.meusgastos.feature.add

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate

data class AddExpenseUiState(
    val date: LocalDate = LocalDate.now(),
    val amountText: String = "",
    val paymentMethod: PaymentMethod? = PaymentMethod.ACTIVOBANK,
    /** Checkbox "Requer ressarcimento?" (ainda sem uso além da tela). */
    val requiresReimbursement: Boolean = false,
    /** Campo "Quem?", exibido quando [requiresReimbursement] está marcado. */
    val reimbursementPerson: String = DEFAULT_REIMBURSEMENT_PERSON,
    val category: ExpenseCategory? = null,
    /** Opções do campo Área: as Áreas do usuário (Configurações), na ordem da planilha. */
    val categories: List<ExpenseCategory> = emptyList(),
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
            description.isNotBlank() &&
            isReimbursementValid

    /**
     * Com "Requer ressarcimento?" marcado (e visível), o "Quem?" precisa ter pelo menos
     * [MIN_REIMBURSEMENT_PERSON_LENGTH] caracteres, sem contar espaços nas pontas.
     */
    private val isReimbursementValid: Boolean
        get() = !showsReimbursement ||
            !requiresReimbursement ||
            reimbursementPerson.trim().length >= MIN_REIMBURSEMENT_PERSON_LENGTH
}

/** Mínimo de caracteres no campo "Quem?" quando o ressarcimento está marcado. */
const val MIN_REIMBURSEMENT_PERSON_LENGTH = 2

/** Nome que já vem preenchido no campo "Quem?". */
const val DEFAULT_REIMBURSEMENT_PERSON = "Thiago"

/** O campo "Requer ressarcimento?" não aparece quando a forma é Thiago. */
val AddExpenseUiState.showsReimbursement: Boolean
    get() = paymentMethod != PaymentMethod.THIAGO

sealed interface AddExpenseEvent {
    data object Saved : AddExpenseEvent
}
