package com.bruthi.aleworld.meusgastos.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.core.ui.R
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
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    ADD(key = AddExpenseKey, labelRes = R.string.nav_add, icon = Icons.Filled.Add),
    LIST(key = ListKey(), labelRes = R.string.nav_list, icon = Icons.AutoMirrored.Filled.List),
    DETAILS(key = DetailsKey, labelRes = R.string.nav_details, icon = Icons.Filled.Info),
    SETTINGS(key = SettingsKey, labelRes = R.string.nav_settings, icon = Icons.Filled.Settings),
}
