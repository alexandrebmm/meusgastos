package com.bruthi.aleworld.meusgastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bruthi.aleworld.meusgastos.feature.add.AddExpenseScreen
import com.bruthi.aleworld.meusgastos.feature.details.DetailsScreen
import com.bruthi.aleworld.meusgastos.feature.list.ListScreen
import com.bruthi.aleworld.meusgastos.feature.settings.SettingsScreen
import com.bruthi.aleworld.meusgastos.ui.theme.MeusGastosTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MeusGastosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppRoot()
                }
            }
        }
    }
}

private sealed class BottomDestination(val route: String, val label: String, val icon: ImageVector) {
    data object Add : BottomDestination("add", "Adicionar", Icons.Filled.Add)
    data object List : BottomDestination("list", "Listar", Icons.AutoMirrored.Filled.List)
    data object Details : BottomDestination("details", "Detalhes", Icons.Filled.Info)
    data object Settings : BottomDestination("settings", "Configurações", Icons.Filled.Settings)

    companion object {
        val items = listOf(Add, List, Details, Settings)
    }
}

@Composable
private fun AppRoot() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                BottomDestination.items.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomDestination.Add.route,
            modifier = Modifier.padding(paddingValues),
        ) {
            composable(BottomDestination.Add.route) { AddExpenseScreen() }
            composable(BottomDestination.List.route) { ListScreen() }
            composable(BottomDestination.Details.route) { DetailsScreen() }
            composable(BottomDestination.Settings.route) { SettingsScreen() }
        }
    }
}
