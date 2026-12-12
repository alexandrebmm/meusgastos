package com.bruthi.aleworld.meusgastos.core.data.backup

import com.bruthi.aleworld.meusgastos.core.database.BudgetEntity
import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Identifica um arquivo de backup do MeusGastos. */
const val BACKUP_FORMAT = "meusgastos-backup"

/** Versão do formato; sobe quando o arquivo mudar de forma incompatível. */
const val BACKUP_VERSION = 1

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

/** Falha ao ler um backup; [message] já é o texto para o usuário. */
class InvalidBackupException(message: String) : Exception(message)

internal fun BackupExpense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id ?: invalid("gasto sem id"),
    date = date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: invalid("gasto com data inválida"),
    amount = amount?.takeIf { it.toBigDecimalOrNull() != null },
    paymentMethod = paymentMethod,
    category = category ?: invalid("gasto sem Área"),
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
    id = id ?: invalid("gasto recorrente sem id"),
    dayOfMonth = dayOfMonth?.takeIf { it in 1..31 } ?: invalid("gasto recorrente com dia inválido"),
    amount = amount?.takeIf { it.toBigDecimalOrNull() != null },
    paymentMethod = paymentMethod ?: invalid("gasto recorrente sem Forma"),
    category = category ?: invalid("gasto recorrente sem Área"),
    place = place.orEmpty(),
    description = description.orEmpty(),
    mode = mode ?: invalid("gasto recorrente sem modo"),
    lastHandledMonth = lastHandledMonth,
)

internal fun BackupBudget.toEntity(): BudgetEntity = BudgetEntity(
    category = category ?: invalid("orçamento sem Área"),
    monthlyLimit = monthlyLimit?.takeIf { it.toBigDecimalOrNull() != null } ?: invalid("orçamento sem limite"),
)

private fun invalid(detail: String): Nothing =
    throw InvalidBackupException("O arquivo de backup está danificado ($detail).")
