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
    data class Failure(val error: BackupError) : BackupExportResult
}

sealed interface BackupReadResult {
    data class Success(val contents: BackupContents, val summary: BackupSummary) : BackupReadResult
    data class Failure(val error: BackupError) : BackupReadResult
}

/** Por que o backup não pôde ser gravado ou lido (o texto fica na apresentação). */
sealed interface BackupError {
    /** O arquivo escolhido não pôde ser criado. */
    data object CannotCreateFile : BackupError

    /** Falha ao gravar o arquivo. */
    data object CannotWriteFile : BackupError

    /** O arquivo escolhido não pôde ser aberto. */
    data object CannotOpenFile : BackupError

    /** Falha ao ler o arquivo. */
    data object CannotReadFile : BackupError

    /** O arquivo não é um backup do MeusGastos. */
    data object NotABackup : BackupError

    /** O backup é de uma versão mais nova do app. */
    data object NewerVersion : BackupError

    /** O arquivo é um backup, mas está danificado ([damage] diz onde). */
    data class Damaged(val damage: BackupDamage) : BackupError
}

/** O que está errado num backup danificado. */
enum class BackupDamage {
    EXPENSE_WITHOUT_ID,
    EXPENSE_INVALID_DATE,
    EXPENSE_WITHOUT_CATEGORY,
    DUPLICATED_EXPENSES,
    RECURRING_WITHOUT_ID,
    RECURRING_INVALID_DAY,
    RECURRING_WITHOUT_PAYMENT_METHOD,
    RECURRING_WITHOUT_CATEGORY,
    RECURRING_WITHOUT_MODE,
    BUDGET_WITHOUT_CATEGORY,
    BUDGET_WITHOUT_LIMIT,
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
