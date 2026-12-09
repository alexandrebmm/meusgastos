package com.bruthi.aleworld.meusgastos.feature.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.settings.CategoriesScreen
import com.bruthi.aleworld.meusgastos.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Configurações". */
@Serializable
data object SettingsKey : NavKey

/** Chave da tela "Áreas", que abre por cima das Configurações (mesma aba). */
@Serializable
data object CategoriesKey : NavKey

/**
 * Registra a tela "Configurações" no `entryProvider` do NavDisplay. [onCategoriesClick]
 * abre a tela "Áreas" (quem navega é o app).
 */
fun EntryProviderScope<NavKey>.settingsEntry(onCategoriesClick: () -> Unit) {
    entry<SettingsKey> { SettingsScreen(onCategoriesClick = onCategoriesClick) }
}

/** Registra a tela "Áreas". [onBack] volta para as Configurações. */
fun EntryProviderScope<NavKey>.categoriesEntry(onBack: () -> Unit) {
    entry<CategoriesKey> { CategoriesScreen(onBack = onBack) }
}
