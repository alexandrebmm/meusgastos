package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.MAX_RECURRING_DAY
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.MIN_RECURRING_DAY
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.DEFAULT_VISIBLE_CATEGORY_NAMES
import java.math.BigDecimal

/** Estado da tela de cadastrar/editar um gasto recorrente. */
data class RecurringExpenseFormUiState(
    /** 0 para um novo. */
    val id: Long = 0L,
    val isLoading: Boolean = false,
    /** true se o gasto recorrente a editar não existe mais. */
    val notFound: Boolean = false,
    val mode: RecurringMode = RecurringMode.AUTO,
    /** Dia do mês como digitado (1 a 31). */
    val dayText: String = "",
    /** Valor como o campo de Valor guarda ("650,00"); vazio = sem valor. */
    val amountText: String = "",
    val paymentMethod: PaymentMethod? = null,
    val paymentMethods: List<PaymentMethod> = emptyList(),
    val category: ExpenseCategory? = null,
    val categories: List<ExpenseCategory> = emptyList(),
    val place: String = "",
    val description: String = "",
    val isSaving: Boolean = false,
    /** Popup "Excluir gasto recorrente?" aberto. */
    val showDeleteConfirmation: Boolean = false,
) {
    val isNew: Boolean get() = id == 0L

    /** O dia, se for um número de 1 a 31; senão null. */
    val day: Int?
        get() = dayText.toIntOrNull()?.takeIf { it in MIN_RECURRING_DAY..MAX_RECURRING_DAY }

    /** Dia preenchido mas fora de 1 a 31. */
    val isDayError: Boolean get() = dayText.isNotEmpty() && day == null

    /** O valor, se for maior que zero; senão null. */
    val amount: BigDecimal?
        get() = amountText.replace(',', '.').toBigDecimalOrNull()?.takeIf { it > BigDecimal.ZERO }

    /** O valor é obrigatório para lançar sozinho; para só lembrar, é opcional. */
    val requiresAmount: Boolean get() = mode == RecurringMode.AUTO

    /** Controla o botão "Salvar". */
    val isFormValid: Boolean
        get() = day != null &&
            paymentMethod != null &&
            category != null &&
            place.isNotBlank() &&
            description.isNotBlank() &&
            (if (requiresAmount) amount != null else amountText.isEmpty() || amount != null)

    /** As Áreas mais usadas, como na tela de adicionar (ver [DEFAULT_VISIBLE_CATEGORY_NAMES]). */
    val shortcutCategories: List<ExpenseCategory>
        get() = DEFAULT_VISIBLE_CATEGORY_NAMES.mapNotNull { name ->
            categories.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }

    /** Todas as Áreas, com as de [shortcutCategories] primeiro. */
    val orderedCategories: List<ExpenseCategory>
        get() {
            val shortcuts = shortcutCategories
            return shortcuts + categories.filterNot { it in shortcuts }
        }
}

sealed interface RecurringExpenseFormEvent {
    /** Salvo ou excluído: a tela volta para a lista. */
    data object Done : RecurringExpenseFormEvent
}
