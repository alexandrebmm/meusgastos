package com.bruthi.aleworld.meusgastos.feature.add

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate

data class AddExpenseUiState(
    val date: LocalDate = LocalDate.now(),
    val amountText: String = "",
    /** Forma escolhida; ao abrir, a primeira da lista das Configurações. */
    val paymentMethod: PaymentMethod? = null,
    /** Opções do campo Forma: as Formas do usuário (Configurações), na ordem da planilha. */
    val paymentMethods: List<PaymentMethod> = emptyList(),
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

/**
 * O campo "Requer ressarcimento?" não aparece quando a Forma está marcada como "Esconde
 * ressarcimento" nas Configurações (ex.: Thiago).
 */
val AddExpenseUiState.showsReimbursement: Boolean
    get() = paymentMethod?.hidesReimbursement != true

/**
 * Áreas exibidas no campo Área antes de "Ver mais", nesta ordem. As que não existirem na
 * lista do usuário (ex.: renomeadas nas Configurações) são ignoradas.
 */
val DEFAULT_VISIBLE_CATEGORY_NAMES = listOf("Alimentação", "Lazer", "Outro", "Moradia", "Transporte")

/** As Áreas de [DEFAULT_VISIBLE_CATEGORY_NAMES] que existem na lista do usuário. */
val AddExpenseUiState.shortcutCategories: List<ExpenseCategory>
    get() = DEFAULT_VISIBLE_CATEGORY_NAMES.mapNotNull { name ->
        categories.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

/**
 * Todas as Áreas, com as de [shortcutCategories] primeiro: ao tocar em "Ver mais", as já
 * exibidas não mudam de lugar e as outras aparecem depois delas, na ordem da planilha.
 */
val AddExpenseUiState.orderedCategories: List<ExpenseCategory>
    get() {
        val shortcuts = shortcutCategories
        return shortcuts + categories.filterNot { it in shortcuts }
    }

sealed interface AddExpenseEvent {
    data object Saved : AddExpenseEvent
}
