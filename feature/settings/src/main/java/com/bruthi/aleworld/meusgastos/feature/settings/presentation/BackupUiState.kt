package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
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
    val message: String? = null,
)

/** Backup lido do arquivo e o resumo exibido no popup de confirmação. */
data class PendingImport(
    val contents: BackupContents,
    val summary: BackupSummary,
)

private val BackupDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")

/** "234 gastos, 3 recorrentes e 2 orçamentos". */
fun BackupSummary.countsLabel(): String =
    "${plural(expenseCount, "gasto", "gastos")}, ${plural(recurringCount, "recorrente", "recorrentes")} e " +
        plural(budgetCount, "orçamento", "orçamentos")

/** Texto do popup de importar. */
fun BackupSummary.importConfirmationText(): String = buildString {
    append("Backup de ${createdAt.format(BackupDateFormatter)}: ${countsLabel()}.\n\n")
    append("Os gastos, recorrentes e orçamentos deste celular serão trocados pelos do backup. ")
    append("Depois, o que não estiver na planilha é enviado a ela.")
    if (unsentOnDevice > 0) {
        append("\n\nAtenção: ${plural(unsentOnDevice, "gasto deste celular ainda não foi", "gastos deste celular ainda não foram")} ")
        append("para a planilha e ${if (unsentOnDevice == 1) "será perdido" else "serão perdidos"}.")
    }
}

/** Nome sugerido para o arquivo: "meusgastos-backup-2026-12-12.json". */
fun backupFileName(today: LocalDate = LocalDate.now()): String = "meusgastos-backup-$today.json"

private fun plural(count: Int, singular: String, plural: String): String =
    if (count == 1) "1 $singular" else "$count $plural"
