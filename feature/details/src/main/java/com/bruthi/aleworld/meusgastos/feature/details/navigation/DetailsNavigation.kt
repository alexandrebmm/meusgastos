package com.bruthi.aleworld.meusgastos.feature.details.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.details.DetailsScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Detalhes". */
@Serializable
data object DetailsKey : NavKey

/** Registra a tela "Detalhes" no `entryProvider` do NavDisplay. */
fun EntryProviderScope<NavKey>.detailsEntry() {
    entry<DetailsKey> { DetailsScreen() }
}
