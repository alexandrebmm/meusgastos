package com.bruthi.aleworld.meusgastos.feature.details.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.details.DetailsScreen
import java.time.YearMonth
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Detalhes". */
@Serializable
data object DetailsKey : NavKey

/**
 * Registra a tela "Detalhes" no `entryProvider` do NavDisplay. [onMonthClick] leva para a
 * tela "Listar" (a feature não conhece a outra; quem navega é o app). [protectedContent]
 * embrulha a tela (o app a usa para pedir a biometria); por padrão, só a exibe.
 */
fun EntryProviderScope<NavKey>.detailsEntry(
    onMonthClick: (YearMonth) -> Unit,
    protectedContent: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    entry<DetailsKey> { protectedContent { DetailsScreen(onMonthClick = onMonthClick) } }
}
