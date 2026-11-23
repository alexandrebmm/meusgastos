package com.bruthi.aleworld.meusgastos.feature.add.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.add.AddExpenseScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela de adicionar um novo gasto. */
@Serializable
data object AddExpenseKey : NavKey

/** Registra a tela de adicionar no `entryProvider` do NavDisplay. */
fun EntryProviderScope<NavKey>.addExpenseEntry() {
    entry<AddExpenseKey> { AddExpenseScreen() }
}
