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
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bruthi.aleworld.meusgastos.ui.comingsoon.ComingSoonScreen

/**
 * Raiz da UI: barra inferior com 4 destinos + NavDisplay (Navigation 3).
 * Abre sempre em "Adicionar".
 *
 * O back stack é uma lista que nós controlamos: [AdicionarKey] fica sempre na base e,
 * no máximo, uma outra aba por cima. Assim, o "voltar" de qualquer aba leva para
 * "Adicionar", e o "voltar" em "Adicionar" fecha o app.
 *
 * [addExpenseScreen] é a tela de novo gasto já existente, passada pela MainActivity.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeusGastosRoot(
    addExpenseScreen: @Composable () -> Unit,
) {
    val backStack = rememberNavBackStack(AdicionarKey)
    val currentKey = backStack.lastOrNull()

    Scaffold(
        // Cada tela trata a barra de status; aqui só reservamos o espaço da barra inferior.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentKey == destination.key,
                        onClick = { backStack.navigateToTopLevel(destination.key) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(
                // Preserva o estado de rememberSaveable de cada tela.
                rememberSaveableStateHolderNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<AdicionarKey> { addExpenseScreen() }
                entry<ListarKey> { ComingSoonScreen("Listar") }
                entry<DetalhesKey> { ComingSoonScreen("Detalhes") }
                entry<ConfiguracoesKey> { ComingSoonScreen("Configurações") }
            },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

/**
 * Troca de aba sem empilhar telas: mantém só [AdicionarKey] na base e coloca [key]
 * por cima (exceto quando o destino é a própria "Adicionar").
 */
private fun NavBackStack<NavKey>.navigateToTopLevel(key: NavKey) {
    if (lastOrNull() == key) return
    while (size > 1) removeAt(lastIndex)
    if (key != AdicionarKey) add(key)
}
