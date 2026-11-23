package com.bruthi.aleworld.meusgastos.feature.list.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.list.ListScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Listar". */
@Serializable
data object ListKey : NavKey

/** Registra a tela "Listar" no `entryProvider` do NavDisplay. */
fun EntryProviderScope<NavKey>.listEntry() {
    entry<ListKey> { ListScreen() }
}
