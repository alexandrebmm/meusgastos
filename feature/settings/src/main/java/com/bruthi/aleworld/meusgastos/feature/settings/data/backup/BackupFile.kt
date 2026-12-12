package com.bruthi.aleworld.meusgastos.feature.settings.data.backup

import com.bruthi.aleworld.meusgastos.core.database.BudgetEntity
import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseEntity
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupDamage
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupError
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Identifica um arquivo de backup do MeusGastos. */
const val BACKUP_FORMAT = "meusgastos-backup"

/** Versão do formato; sobe quando o arquivo mudar de forma incompatível. */
const val BACKUP_VERSION = 1

/** Arquivo JSON. Campos anuláveis: um arquivo editado ou corrompido é conferido ao ler. */
internal data class BackupFile(
    val format: String? = null,
    val version: Int? = null,
    val createdAt: String? = null,
    val expenses: List<BackupExpense>? = null,
    val recurringExpenses: List<BackupRecurringExpense>? = null,
    val budgets: List<BackupBudget>? = null,
)

internal data class BackupExpense(
    val id: Long? = null,
    /** "yyyy-MM-dd". */
    val date: String? = null,
    /** String decimal ("12.50"; ressarcimentos negativos) ou null. */
    val amount: String? = null,
    val paymentMethod: String? = null,
    val category: String? = null,
    val place: String? = null,
    val description: String? = null,
    val synced: Boolean? = null,
    /** "yyyy-MM-dd HH:mm:ss.SSS". */
    val createdAt: String? = null,
    val reimbursementOfId: Long? = null,
    val remoteId: String? = null,
    val editPending: Boolean? = null,
    val expectedReimbursement: String? = null,
)

internal data class BackupRecurringExpense(
    val id: Long? = null,
    val dayOfMonth: Int? = null,
    val amount: String? = null,
    val paymentMethod: String? = null,
    val category: String? = null,
    val place: String? = null,
    val description: String? = null,
    val mode: String? = null,
    val lastHandledMonth: String? = null,
)

internal data class BackupBudget(
    val category: String? = null,
    val monthlyLimit: String? = null,
)

/** Mesmo formato do Room (ver LocalDateTimeConverter). */
internal val BackupDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")

internal fun ExpenseEntity.toBackup() = BackupExpense(
    id = id,
    date = date.toString(),
    amount = amount,
    paymentMethod = paymentMethod,
    category = category,
    place = place,
    description = description,
    synced = synced,
    createdAt = createdAt.format(BackupDateTimeFormatter),
    reimbursementOfId = reimbursementOfId,
    remoteId = remoteId,
    editPending = editPending,
    expectedReimbursement = expectedReimbursement,
)

internal fun RecurringExpenseEntity.toBackup() = BackupRecurringExpense(
    id = id,
    dayOfMonth = dayOfMonth,
    amount = amount,
    paymentMethod = paymentMethod,
    category = category,
    place = place,
    description = description,
    mode = mode,
    lastHandledMonth = lastHandledMonth,
)

internal fun BudgetEntity.toBackup() = BackupBudget(category = category, monthlyLimit = monthlyLimit)

/** Falha ao ler um backup; [error] diz o motivo. */
class InvalidBackupException(val error: BackupError) : Exception(error.toString())

internal fun BackupExpense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id ?: invalid(BackupDamage.EXPENSE_WITHOUT_ID),
    date = date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: invalid(BackupDamage.EXPENSE_INVALID_DATE),
    amount = amount?.takeIf { it.toBigDecimalOrNull() != null },
    paymentMethod = paymentMethod,
    category = category ?: invalid(BackupDamage.EXPENSE_WITHOUT_CATEGORY),
    place = place.orEmpty(),
    description = description.orEmpty(),
    synced = synced ?: false,
    createdAt = createdAt
        ?.let { runCatching { LocalDateTime.parse(it, BackupDateTimeFormatter) }.getOrNull() }
        ?: LocalDateTime.now(),
    reimbursementOfId = reimbursementOfId,
    remoteId = remoteId,
    editPending = editPending ?: false,
    expectedReimbursement = expectedReimbursement?.takeIf { it.toBigDecimalOrNull() != null },
)

internal fun BackupRecurringExpense.toEntity(): RecurringExpenseEntity = RecurringExpenseEntity(
    id = id ?: invalid(BackupDamage.RECURRING_WITHOUT_ID),
    dayOfMonth = dayOfMonth?.takeIf { it in 1..31 } ?: invalid(BackupDamage.RECURRING_INVALID_DAY),
    amount = amount?.takeIf { it.toBigDecimalOrNull() != null },
    paymentMethod = paymentMethod ?: invalid(BackupDamage.RECURRING_WITHOUT_PAYMENT_METHOD),
    category = category ?: invalid(BackupDamage.RECURRING_WITHOUT_CATEGORY),
    place = place.orEmpty(),
    description = description.orEmpty(),
    mode = mode ?: invalid(BackupDamage.RECURRING_WITHOUT_MODE),
    lastHandledMonth = lastHandledMonth,
)

internal fun BackupBudget.toEntity(): BudgetEntity = BudgetEntity(
    category = category ?: invalid(BackupDamage.BUDGET_WITHOUT_CATEGORY),
    monthlyLimit = monthlyLimit?.takeIf { it.toBigDecimalOrNull() != null } ?: invalid(BackupDamage.BUDGET_WITHOUT_LIMIT),
)

private fun invalid(damage: BackupDamage): Nothing =
    throw InvalidBackupException(BackupError.Damaged(damage))
