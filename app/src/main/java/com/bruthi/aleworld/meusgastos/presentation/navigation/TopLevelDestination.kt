package com.bruthi.aleworld.meusgastos.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.AddExpenseKey
import com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation.DetailsKey
import com.bruthi.aleworld.meusgastos.feature.list.presentation.navigation.ListKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.SettingsKey

/**
 * Destinos da barra inferior, na ordem em que aparecem. Cada chave de navegação
 * pertence ao seu módulo de feature; aqui só se monta a barra.
 */
enum class TopLevelDestination(
    val key: NavKey,
    val label: String,
    val icon: ImageVector,
) {
    ADD(key = AddExpenseKey, label = "Adicionar", icon = Icons.Filled.Add),
    LIST(key = ListKey(), label = "Listar", icon = Icons.AutoMirrored.Filled.List),
    DETAILS(key = DetailsKey, label = "Detalhes", icon = Icons.Filled.Info),
    SETTINGS(key = SettingsKey, label = "Configurações", icon = Icons.Filled.Settings),
}
