package com.bruthi.aleworld.meusgastos.feature.settings.domain.model

import com.bruthi.aleworld.meusgastos.core.database.BudgetEntity
import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseEntity
import java.time.LocalDateTime

/**
 * Conteúdo de um backup, já no formato do banco: tudo o que só existe no celular. As Áreas,
 * as Formas e as credenciais não entram (as duas primeiras vêm da planilha; a senha nunca
 * sai do celular).
 */
data class BackupContents(
    val createdAt: LocalDateTime,
    val expenses: List<ExpenseEntity>,
    val recurringExpenses: List<RecurringExpenseEntity>,
    val budgets: List<BudgetEntity>,
)

sealed interface BackupExportResult {
    data class Success(val summary: BackupSummary) : BackupExportResult
    data class Failure(val message: String) : BackupExportResult
}

sealed interface BackupReadResult {
    data class Success(val contents: BackupContents, val summary: BackupSummary) : BackupReadResult
    data class Failure(val message: String) : BackupReadResult
}

/**
 * Resumo de um backup: quando foi feito e quanto tem. [unsentOnDevice]: gastos deste
 * celular que ainda não foram para a planilha (somem ao importar).
 */
data class BackupSummary(
    val createdAt: LocalDateTime,
    val expenseCount: Int,
    val recurringCount: Int,
    val budgetCount: Int,
    val unsentOnDevice: Int = 0,
)
