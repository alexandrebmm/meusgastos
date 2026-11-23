package com.bruthi.aleworld.meusgastos.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Chaves de navegação (Navigation 3). Cada tela é identificada por um objeto
 * serializável, o que permite ao back stack sobreviver à recriação da Activity.
 */
@Serializable
data object AdicionarKey : NavKey

@Serializable
data object ListarKey : NavKey

@Serializable
data object DetalhesKey : NavKey

@Serializable
data object ConfiguracoesKey : NavKey

/** Destinos da barra inferior, na ordem em que aparecem. */
enum class TopLevelDestination(
    val key: NavKey,
    val label: String,
    val icon: ImageVector,
) {
    ADICIONAR(key = AdicionarKey, label = "Adicionar", icon = Icons.Filled.Add),
    LISTAR(key = ListarKey, label = "Listar", icon = Icons.AutoMirrored.Filled.List),
    DETALHES(key = DetalhesKey, label = "Detalhes", icon = Icons.Filled.Info),
    CONFIGURACOES(key = ConfiguracoesKey, label = "Configurações", icon = Icons.Filled.Settings),
}
