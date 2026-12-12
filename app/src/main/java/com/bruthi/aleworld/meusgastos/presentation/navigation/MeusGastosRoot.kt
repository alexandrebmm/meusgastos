package com.bruthi.aleworld.meusgastos.presentation.navigation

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.AddExpenseKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.EditExpenseKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.RecurringExpenseFormKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.RecurringExpensesKey
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.addExpenseEntry
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.editExpenseEntry
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.recurringExpenseFormEntry
import com.bruthi.aleworld.meusgastos.feature.add.presentation.navigation.recurringExpensesEntry
import com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation.CategoryTrendKey
import com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation.MonthSummaryKey
import com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation.categoryTrendEntry
import com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation.detailsEntry
import com.bruthi.aleworld.meusgastos.feature.details.presentation.navigation.monthSummaryEntry
import com.bruthi.aleworld.meusgastos.feature.list.presentation.navigation.ListKey
import com.bruthi.aleworld.meusgastos.feature.list.presentation.navigation.listEntry
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.CredentialsSetupGate
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.BackupKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.BudgetsKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.CategoriesKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.PaymentMethodsKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.SettingsKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.backupEntry
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.budgetsEntry
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.categoriesEntry
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.paymentMethodsEntry
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation.settingsEntry
import com.bruthi.aleworld.meusgastos.presentation.biometric.BiometricGate
import com.bruthi.aleworld.meusgastos.presentation.navigation.dataprovider.TopLevelDestinationPreviewParameterProvider

/**
 * Raiz da UI: barra inferior com 4 destinos + NavDisplay (Navigation 3).
 * Abre sempre em "Adicionar".
 *
 * O back stack é uma lista que nós controlamos: [AddExpenseKey] fica sempre na base e,
 * no máximo, uma outra aba por cima. Assim, o "voltar" de qualquer aba leva para
 * "Adicionar", e o "voltar" em "Adicionar" fecha o app.
 *
 * Telas internas de uma aba (ex.: "Áreas" e "Formas", abertas pelas Configurações) entram por cima da
 * aba e saem com o "voltar"; a barra inferior continua destacando a aba de baixo.
 *
 * Na tela "Detalhes", tocar num mês com gastos no celular abre o "Resumo do mês" por cima
 * dela; o "Ver gastos" do resumo (ou tocar num mês que só está na planilha) abre a
 * "Listar" com aquele mês ([ListKey.month]), como uma aba por cima de "Adicionar".
 *
 * "Gastos recorrentes" (e o formulário de cada um) abre por cima das Configurações. Tocar
 * na notificação de lembrete de um deles aumenta [openAddRequests], o que volta para
 * "Adicionar" (já preenchida pela própria tela).
 *
 * Por cima de tudo, [CredentialsSetupGate] guia o primeiro acesso: sem URL do Apps Script,
 * explica como criar a planilha (e leva às Configurações para colar a URL); sem senha
 * salva no celular, pede login e senha.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeusGastosRoot(openAddRequests: Int = 0) {
    val backStack = rememberNavBackStack(AddExpenseKey)
    LaunchedEffect(openAddRequests) {
        if (openAddRequests > 0) backStack.navigateToTopLevel(AddExpenseKey)
    }
    // A aba destacada é a da última chave de aba da pilha (ignora telas internas).
    val currentKey = backStack.lastOrNull { key ->
        TopLevelDestination.entries.any { key.isSameDestinationAs(it.key) }
    }

    Scaffold(
        // Cada tela trata a barra de status; aqui só reservamos o espaço da barra inferior.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            MeusGastosBottomBar(
                currentKey = currentKey,
                onDestinationSelected = { key -> backStack.navigateToTopLevel(key) },
            )
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(
                // Preserva o estado de rememberSaveable de cada tela.
                rememberSaveableStateHolderNavEntryDecorator(),
            ),
            entryProvider = entryProvider<NavKey> {
                addExpenseEntry()
                // "Listar" e "Detalhes" pedem a biometria, se ela estiver ligada.
                listEntry(
                    onEditExpense = { id -> backStack.add(EditExpenseKey(id)) },
                    protectedContent = { content -> BiometricGate(content = content) },
                )
                // "Editar despesa" abre por cima da "Listar" e também pede a biometria.
                editExpenseEntry(
                    onBack = { backStack.removeLastOrNull() },
                    protectedContent = { content -> BiometricGate(content = content) },
                )
                detailsEntry(
                    onMonthClick = { month ->
                        backStack.navigateToTopLevel(ListKey(month = month.toString()))
                    },
                    onMonthSummaryClick = { month -> backStack.add(MonthSummaryKey(month.toString())) },
                    onCategoryTrendClick = { backStack.add(CategoryTrendKey()) },
                    protectedContent = { content -> BiometricGate(content = content) },
                )
                monthSummaryEntry(
                    onBack = { backStack.removeLastOrNull() },
                    onSeeExpenses = { month ->
                        backStack.navigateToTopLevel(ListKey(month = month.toString()))
                    },
                    onCategoryClick = { name -> backStack.add(CategoryTrendKey(categoryName = name)) },
                    protectedContent = { content -> BiometricGate(content = content) },
                )
                // "Evolução por Área" abre por cima de "Detalhes" ou do "Resumo do mês".
                categoryTrendEntry(
                    onBack = { backStack.removeLastOrNull() },
                    onMonthClick = { month ->
                        backStack.navigateToTopLevel(ListKey(month = month.toString()))
                    },
                    protectedContent = { content -> BiometricGate(content = content) },
                )
                settingsEntry(
                    onCategoriesClick = { backStack.add(CategoriesKey) },
                    onPaymentMethodsClick = { backStack.add(PaymentMethodsKey) },
                    onRecurringExpensesClick = { backStack.add(RecurringExpensesKey) },
                    onBudgetsClick = { backStack.add(BudgetsKey) },
                    onBackupClick = { backStack.add(BackupKey) },
                )
                budgetsEntry(onBack = { backStack.removeLastOrNull() })
                backupEntry(onBack = { backStack.removeLastOrNull() })
                categoriesEntry(onBack = { backStack.removeLastOrNull() })
                paymentMethodsEntry(onBack = { backStack.removeLastOrNull() })
                recurringExpensesEntry(
                    onBack = { backStack.removeLastOrNull() },
                    onAdd = { backStack.add(RecurringExpenseFormKey()) },
                    onEdit = { id -> backStack.add(RecurringExpenseFormKey(id)) },
                )
                recurringExpenseFormEntry(onBack = { backStack.removeLastOrNull() })
            },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }

    CredentialsSetupGate(
        onNavigateToSettings = { backStack.navigateToTopLevel(SettingsKey) },
    )
}

/** Barra inferior com os destinos de [TopLevelDestination]; destaca o de [currentKey]. */
@Composable
internal fun MeusGastosBottomBar(
    currentKey: NavKey?,
    onDestinationSelected: (NavKey) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentKey.isSameDestinationAs(destination.key),
                onClick = { onDestinationSelected(destination.key) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(stringResource(destination.labelRes)) },
            )
        }
    }
}

/**
 * true se as duas chaves são da mesma aba. Compara a classe, e não a chave inteira, porque
 * a [ListKey] pode trazer um mês (quando vem da tela "Detalhes").
 */
private fun NavKey?.isSameDestinationAs(other: NavKey): Boolean =
    this != null && this::class == other::class

/**
 * Troca de aba sem empilhar telas: mantém só [AddExpenseKey] na base e coloca [key]
 * por cima (exceto quando o destino é a própria "Adicionar"). Tocar na aba que já está
 * aberta não faz nada, a não ser que [key] traga um mês para a "Listar". Numa tela interna
 * (ex.: "Áreas"), tocar na própria aba volta para a tela da aba.
 */
private fun NavBackStack<NavKey>.navigateToTopLevel(key: NavKey) {
    val last = lastOrNull()
    if (last == key) return
    if (last.isSameDestinationAs(key) && key == ListKey()) return
    while (size > 1) removeAt(lastIndex)
    if (key != AddExpenseKey) add(key)
}

// region Preview

// O MeusGastosRoot não tem preview: ele monta as telas reais, e a de adicionar depende de
// um ViewModel do Hilt, que não existe no preview. A barra inferior é exibida à parte.
@Preview(showBackground = true)
@Composable
private fun MeusGastosBottomBarPreview(
    @PreviewParameter(TopLevelDestinationPreviewParameterProvider::class) selected: TopLevelDestination,
) {
    MeusGastosTheme(dynamicColor = false) {
        MeusGastosBottomBar(
            currentKey = selected.key,
            onDestinationSelected = {},
        )
    }
}

// endregion
