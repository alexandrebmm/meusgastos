package com.bruthi.aleworld.meusgastos.feature.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Configurações". */
@Serializable
data object SettingsKey : NavKey

/** Registra a tela "Configurações" no `entryProvider` do NavDisplay. */
fun EntryProviderScope<NavKey>.settingsEntry() {
    entry<SettingsKey> { SettingsScreen() }
}
