package com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.details.presentation.CategoryTrendScreen
import com.bruthi.aleworld.meusgastos.feature.details.presentation.DetailsScreen
import com.bruthi.aleworld.meusgastos.feature.details.presentation.MonthSummaryScreen
import java.time.YearMonth
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Detalhes". */
@Serializable
data object DetailsKey : NavKey

/** Chave do "Resumo do mês" ([month] = "yyyy-MM"), que abre por cima de "Detalhes". */
@Serializable
data class MonthSummaryKey(val month: String) : NavKey

/**
 * Chave da "Evolução por Área". [categoryName] é a Área inicial (vinda do "Resumo do mês");
 * null (vinda de "Detalhes") começa pela primeira Área.
 */
@Serializable
data class CategoryTrendKey(val categoryName: String? = null) : NavKey

/**
 * Registra a tela "Detalhes" no `entryProvider` do NavDisplay. [onMonthSummaryClick] abre o
 * "Resumo do mês" de um mês com gastos no celular; [onMonthClick] leva para a "Listar" um
 * mês que só está na planilha (a feature não conhece a outra; quem navega é o app);
 * [onCategoryTrendClick] abre a "Evolução por Área".
 * [protectedContent] embrulha a tela (o app a usa para pedir a biometria); por padrão, só
 * a exibe.
 */
fun EntryProviderScope<NavKey>.detailsEntry(
    onMonthClick: (YearMonth) -> Unit,
    onMonthSummaryClick: (YearMonth) -> Unit,
    onCategoryTrendClick: () -> Unit,
    protectedContent: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    entry<DetailsKey> {
        protectedContent {
            DetailsScreen(
                onMonthClick = onMonthClick,
                onMonthSummaryClick = onMonthSummaryClick,
                onCategoryTrendClick = onCategoryTrendClick,
            )
        }
    }
}

/**
 * Registra o "Resumo do mês". [onBack] volta para "Detalhes"; [onSeeExpenses] abre a
 * "Listar" com o mês; [onCategoryClick] abre a "Evolução por Área" da Área tocada.
 * [protectedContent] como em [detailsEntry].
 */
fun EntryProviderScope<NavKey>.monthSummaryEntry(
    onBack: () -> Unit,
    onSeeExpenses: (YearMonth) -> Unit,
    onCategoryClick: (categoryName: String) -> Unit,
    protectedContent: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    entry<MonthSummaryKey> { key ->
        protectedContent {
            MonthSummaryScreen(
                month = YearMonth.parse(key.month),
                onBack = onBack,
                onSeeExpenses = onSeeExpenses,
                onCategoryClick = { category -> onCategoryClick(category.name) },
            )
        }
    }
}

/**
 * Registra a "Evolução por Área". [onBack] volta para a tela anterior; [onMonthClick] abre
 * a "Listar" com um mês que só está na planilha. [protectedContent] como em [detailsEntry].
 */
fun EntryProviderScope<NavKey>.categoryTrendEntry(
    onBack: () -> Unit,
    onMonthClick: (YearMonth) -> Unit,
    protectedContent: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    entry<CategoryTrendKey> { key ->
        protectedContent {
            CategoryTrendScreen(
                categoryName = key.categoryName,
                onBack = onBack,
                onMonthClick = onMonthClick,
            )
        }
    }
}
