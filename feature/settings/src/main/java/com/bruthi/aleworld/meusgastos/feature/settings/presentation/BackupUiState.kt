package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.annotation.PluralsRes
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.pluralText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupDamage
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupError
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupSummary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Estado da tela "Backup". */
data class BackupUiState(
    /** true enquanto exporta, lê ou importa (botões desativados). */
    val isWorking: Boolean = false,
    /** Backup lido e esperando a confirmação para importar; null sem popup. */
    val pendingImport: PendingImport? = null,
    /** Mensagem para a snackbar; null sem mensagem. */
    val message: UiText? = null,
)

/** Backup lido do arquivo e o resumo exibido no popup de confirmação. */
data class PendingImport(
    val contents: BackupContents,
    val summary: BackupSummary,
)

private val BackupDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")

/** "234 gastos, 3 recorrentes e 2 orçamentos". */
fun BackupSummary.countsLabel(): UiText = uiText(
    R.string.backup_counts,
    countText(R.plurals.backup_expense_count, expenseCount),
    countText(R.plurals.backup_recurring_count, recurringCount),
    countText(R.plurals.backup_budget_count, budgetCount),
)

/**
 * "1 gasto", "0 gastos", "3 gastos". Em pt-BR o Android usa a forma "one" também para o
 * zero; aqui o zero fica no plural, como sempre foi ("0 orçamentos").
 */
private fun countText(@PluralsRes id: Int, count: Int): UiText =
    UiText.Plural(id, count = if (count == 0) PLURAL_FORM_COUNT else count, args = listOf(count))

/** Quantidade qualquer que cai na forma "other" (plural). */
private const val PLURAL_FORM_COUNT = 2

/** Texto do popup de importar. */
fun BackupSummary.importConfirmationText(): UiText = UiText.Joined(
    parts = listOfNotNull(
        uiText(R.string.backup_import_header, createdAt.format(BackupDateFormatter), countsLabel()),
        uiText(R.string.backup_import_explanation),
        pluralText(R.plurals.backup_unsent_warning, unsentOnDevice).takeIf { unsentOnDevice > 0 },
    ),
    separator = "\n\n",
)

/** Nome sugerido para o arquivo: "meusgastos-backup-2026-12-12.json". */
fun backupFileName(today: LocalDate = LocalDate.now()): String = "meusgastos-backup-$today.json"

/** Mensagem do erro ao gravar ou ler o backup. */
fun BackupError.toUiText(): UiText = when (this) {
    BackupError.CannotCreateFile -> uiText(R.string.backup_error_cannot_create_file)
    BackupError.CannotWriteFile -> uiText(R.string.backup_error_cannot_write_file)
    BackupError.CannotOpenFile -> uiText(R.string.backup_error_cannot_open_file)
    BackupError.CannotReadFile -> uiText(R.string.backup_error_cannot_read_file)
    BackupError.NotABackup -> uiText(R.string.backup_error_not_a_backup)
    BackupError.NewerVersion -> uiText(R.string.backup_error_newer_version)
    is BackupError.Damaged -> uiText(R.string.backup_error_damaged, uiText(damage.textRes))
}

/** O que está danificado, como aparece entre parênteses na mensagem. */
private val BackupDamage.textRes: Int
    get() = when (this) {
        BackupDamage.EXPENSE_WITHOUT_ID -> R.string.backup_damage_expense_without_id
        BackupDamage.EXPENSE_INVALID_DATE -> R.string.backup_damage_expense_invalid_date
        BackupDamage.EXPENSE_WITHOUT_CATEGORY -> R.string.backup_damage_expense_without_category
        BackupDamage.DUPLICATED_EXPENSES -> R.string.backup_damage_duplicated_expenses
        BackupDamage.RECURRING_WITHOUT_ID -> R.string.backup_damage_recurring_without_id
        BackupDamage.RECURRING_INVALID_DAY -> R.string.backup_damage_recurring_invalid_day
        BackupDamage.RECURRING_WITHOUT_PAYMENT_METHOD -> R.string.backup_damage_recurring_without_payment_method
        BackupDamage.RECURRING_WITHOUT_CATEGORY -> R.string.backup_damage_recurring_without_category
        BackupDamage.RECURRING_WITHOUT_MODE -> R.string.backup_damage_recurring_without_mode
        BackupDamage.BUDGET_WITHOUT_CATEGORY -> R.string.backup_damage_budget_without_category
        BackupDamage.BUDGET_WITHOUT_LIMIT -> R.string.backup_damage_budget_without_limit
    }
