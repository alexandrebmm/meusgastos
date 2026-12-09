package com.bruthi.aleworld.meusgastos.feature.list.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.list.ListScreen
import java.time.YearMonth
import kotlinx.serialization.Serializable

/**
 * Chave de navegação (Navigation 3) da tela "Listar". [month] ("yyyy-MM") é o mês a
 * exibir ao abrir a tela pela "Detalhes"; null pela barra inferior (fica o mês que já
 * estava escolhido).
 */
@Serializable
data class ListKey(val month: String? = null) : NavKey

/** Registra a tela "Listar" no `entryProvider` do NavDisplay. */
fun EntryProviderScope<NavKey>.listEntry() {
    entry<ListKey> { key -> ListScreen(requestedMonth = key.month?.let(YearMonth::parse)) }
}
