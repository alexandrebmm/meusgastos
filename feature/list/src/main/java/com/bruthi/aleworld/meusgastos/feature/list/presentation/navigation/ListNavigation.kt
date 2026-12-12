package com.bruthi.aleworld.meusgastos.feature.list.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.list.presentation.ListScreen
import java.time.YearMonth
import kotlinx.serialization.Serializable

/**
 * Chave de navegação (Navigation 3) da tela "Listar". [month] ("yyyy-MM") é o mês a
 * exibir ao abrir a tela pela "Detalhes"; null pela barra inferior (fica o mês que já
 * estava escolhido).
 */
@Serializable
data class ListKey(val month: String? = null) : NavKey

/**
 * Registra a tela "Listar" no `entryProvider` do NavDisplay. [onEditExpense] abre a edição
 * de um gasto (quem navega é o app). [protectedContent] embrulha a tela (o app a usa para
 * pedir a biometria); por padrão, só a exibe.
 */
fun EntryProviderScope<NavKey>.listEntry(
    onEditExpense: (Long) -> Unit = {},
    protectedContent: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    entry<ListKey> { key ->
        protectedContent {
            ListScreen(
                requestedMonth = key.month?.let(YearMonth::parse),
                onEditExpense = onEditExpense,
            )
        }
    }
}
