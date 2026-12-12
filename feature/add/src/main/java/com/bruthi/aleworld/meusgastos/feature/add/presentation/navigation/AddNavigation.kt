package com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.AddExpenseScreen
import com.bruthi.aleworld.meusgastos.feature.add.presentation.edit.EditExpenseScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela de adicionar um novo gasto. */
@Serializable
data object AddExpenseKey : NavKey

/** Registra a tela de adicionar no `entryProvider` do NavDisplay. */
fun EntryProviderScope<NavKey>.addExpenseEntry() {
    entry<AddExpenseKey> { AddExpenseScreen() }
}

/** Chave da tela "Editar despesa" do gasto [expenseId] (id no celular). */
@Serializable
data class EditExpenseKey(val expenseId: Long) : NavKey

/**
 * Registra a tela "Editar despesa". [onBack] volta para a tela anterior (Listar).
 * [protectedContent] embrulha a tela (o app a usa para pedir a biometria, como na Listar).
 */
fun EntryProviderScope<NavKey>.editExpenseEntry(
    onBack: () -> Unit,
    protectedContent: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    entry<EditExpenseKey> { key ->
        protectedContent { EditExpenseScreen(expenseId = key.expenseId, onBack = onBack) }
    }
}
