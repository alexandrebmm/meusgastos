package com.bruthi.aleworld.meusgastos.feature.settings.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BackupScreen
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BudgetsScreen
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.CategoriesScreen
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.PaymentMethodsScreen
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.SettingsScreen
import kotlinx.serialization.Serializable

/** Chave de navegação (Navigation 3) da tela "Configurações". */
@Serializable
data object SettingsKey : NavKey

/** Chave da tela "Áreas", que abre por cima das Configurações (mesma aba). */
@Serializable
data object CategoriesKey : NavKey

/** Chave da tela "Formas", que abre por cima das Configurações (mesma aba). */
@Serializable
data object PaymentMethodsKey : NavKey

/** Chave da tela "Orçamentos", que abre por cima das Configurações (mesma aba). */
@Serializable
data object BudgetsKey : NavKey

/** Chave da tela "Backup", que abre por cima das Configurações (mesma aba). */
@Serializable
data object BackupKey : NavKey

/**
 * Registra a tela "Configurações" no `entryProvider` do NavDisplay. [onCategoriesClick],
 * [onPaymentMethodsClick] e [onRecurringExpensesClick] abrem as telas "Áreas", "Formas" e
 * "Gastos recorrentes" (quem navega é o app).
 */
fun EntryProviderScope<NavKey>.settingsEntry(
    onCategoriesClick: () -> Unit,
    onPaymentMethodsClick: () -> Unit,
    onRecurringExpensesClick: () -> Unit,
    onBudgetsClick: () -> Unit,
    onBackupClick: () -> Unit,
) {
    entry<SettingsKey> {
        SettingsScreen(
            onCategoriesClick = onCategoriesClick,
            onPaymentMethodsClick = onPaymentMethodsClick,
            onRecurringExpensesClick = onRecurringExpensesClick,
            onBudgetsClick = onBudgetsClick,
            onBackupClick = onBackupClick,
        )
    }
}

/** Registra a tela "Áreas". [onBack] volta para as Configurações. */
fun EntryProviderScope<NavKey>.categoriesEntry(onBack: () -> Unit) {
    entry<CategoriesKey> { CategoriesScreen(onBack = onBack) }
}

/** Registra a tela "Formas". [onBack] volta para as Configurações. */
fun EntryProviderScope<NavKey>.paymentMethodsEntry(onBack: () -> Unit) {
    entry<PaymentMethodsKey> { PaymentMethodsScreen(onBack = onBack) }
}

/** Registra a tela "Orçamentos". [onBack] volta para as Configurações. */
fun EntryProviderScope<NavKey>.budgetsEntry(onBack: () -> Unit) {
    entry<BudgetsKey> { BudgetsScreen(onBack = onBack) }
}

/** Registra a tela "Backup". [onBack] volta para as Configurações. */
fun EntryProviderScope<NavKey>.backupEntry(onBack: () -> Unit) {
    entry<BackupKey> { BackupScreen(onBack = onBack) }
}
