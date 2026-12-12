package com.bruthi.aleworld.meusgastos.feature.settings.data.backup

import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupDamage
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupError
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException
import java.time.LocalDateTime

/** Converte o [BackupContents] de e para o JSON do arquivo de backup. */
object BackupSerializer {

    private val gson = GsonBuilder().setPrettyPrinting().serializeNulls().create()

    fun encode(contents: BackupContents): String = gson.toJson(
        BackupFile(
            format = BACKUP_FORMAT,
            version = BACKUP_VERSION,
            createdAt = contents.createdAt.format(BackupDateTimeFormatter),
            expenses = contents.expenses.map { it.toBackup() },
            recurringExpenses = contents.recurringExpenses.map { it.toBackup() },
            budgets = contents.budgets.map { it.toBackup() },
        ),
    )

    /**
     * Lê o JSON. Lança [InvalidBackupException] se não for um backup do MeusGastos, se for
     * de uma versão mais nova do app ou se estiver danificado. Ligações de ressarcimento
     * para gastos que não estão no arquivo são desfeitas.
     */
    fun decode(json: String): BackupContents {
        val file = try {
            gson.fromJson(json, BackupFile::class.java)
        } catch (e: JsonParseException) {
            null
        } ?: throw InvalidBackupException(BackupError.NotABackup)

        if (file.format != BACKUP_FORMAT) {
            throw InvalidBackupException(BackupError.NotABackup)
        }
        val version = file.version ?: 0
        if (version > BACKUP_VERSION) {
            throw InvalidBackupException(BackupError.NewerVersion)
        }

        val expenses = file.expenses.orEmpty().map { it.toEntity() }
        val ids = expenses.map { it.id }.toSet()
        if (ids.size != expenses.size) {
            throw InvalidBackupException(BackupError.Damaged(BackupDamage.DUPLICATED_EXPENSES))
        }
        return BackupContents(
            createdAt = file.createdAt
                ?.let { runCatching { LocalDateTime.parse(it, BackupDateTimeFormatter) }.getOrNull() }
                ?: LocalDateTime.now(),
            expenses = expenses.map { entity ->
                if (entity.reimbursementOfId != null && entity.reimbursementOfId !in ids) {
                    entity.copy(reimbursementOfId = null)
                } else {
                    entity
                }
            },
            recurringExpenses = file.recurringExpenses.orEmpty().map { it.toEntity() },
            budgets = file.budgets.orEmpty().map { it.toEntity() }.distinctBy { it.category.lowercase() },
        )
    }
}
