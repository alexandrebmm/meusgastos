package com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.RecurringExpenseFormScreen
import com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.RecurringExpensesScreen
import kotlinx.serialization.Serializable

/** Chave da tela "Gastos recorrentes" (aberta pelas Configurações). */
@Serializable
data object RecurringExpensesKey : NavKey

/** Chave do formulário de gasto recorrente: novo ([id] null) ou edição. */
@Serializable
data class RecurringExpenseFormKey(val id: Long? = null) : NavKey

/**
 * Registra a lista. [onAdd] e [onEdit] abrem o formulário; [onBack] volta para as
 * Configurações (quem navega é o app).
 */
fun EntryProviderScope<NavKey>.recurringExpensesEntry(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
) {
    entry<RecurringExpensesKey> {
        RecurringExpensesScreen(onBack = onBack, onAdd = onAdd, onEdit = onEdit)
    }
}

/** Registra o formulário. [onBack] volta para a lista (também depois de salvar ou excluir). */
fun EntryProviderScope<NavKey>.recurringExpenseFormEntry(onBack: () -> Unit) {
    entry<RecurringExpenseFormKey> { key ->
        RecurringExpenseFormScreen(id = key.id, onBack = onBack)
    }
}
