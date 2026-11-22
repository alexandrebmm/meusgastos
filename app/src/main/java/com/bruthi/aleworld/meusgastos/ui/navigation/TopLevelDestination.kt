package com.bruthi.aleworld.meusgastos.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** Destinos da barra inferior, na ordem em que aparecem. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    ADICIONAR(route = "adicionar", label = "Adicionar", icon = Icons.Filled.Add),
    LISTAR(route = "listar", label = "Listar", icon = Icons.AutoMirrored.Filled.List),
    DETALHES(route = "detalhes", label = "Detalhes", icon = Icons.Filled.Info),
    CONFIGURACOES(route = "configuracoes", label = "Configurações", icon = Icons.Filled.Settings),
}
