package com.bruthi.aleworld.meusgastos.ui.navigation

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bruthi.aleworld.meusgastos.ui.comingsoon.ComingSoonScreen

/**
 * Raiz da UI: barra inferior com 4 destinos + NavHost. Abre sempre em "Adicionar".
 *
 * [addExpenseScreen] é a tela de novo gasto já existente, passada pela MainActivity.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeusGastosRoot(
    addExpenseScreen: @Composable () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        // Cada tela trata a barra de status; aqui só reservamos o espaço da barra inferior.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                // Evita empilhar telas ao alternar entre as abas.
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.ADICIONAR.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable(TopLevelDestination.ADICIONAR.route) { addExpenseScreen() }
            composable(TopLevelDestination.LISTAR.route) { ComingSoonScreen("Listar") }
            composable(TopLevelDestination.DETALHES.route) { ComingSoonScreen("Detalhes") }
            composable(TopLevelDestination.CONFIGURACOES.route) { ComingSoonScreen("Configurações") }
        }
    }
}
