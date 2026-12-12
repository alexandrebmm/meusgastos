package com.bruthi.aleworld.meusgastos.core.data.backup

import android.net.Uri
import java.time.LocalDateTime

/**
 * Backup dos dados que só existem no celular (gastos, recorrentes, orçamentos e valores
 * combinados dos ressarcimentos) num arquivo JSON escolhido pelo usuário.
 */
interface BackupRepository {

    /** Grava o backup em [uri] (arquivo criado pelo seletor do Android). */
    suspend fun export(uri: Uri): BackupExportResult

    /** Lê e confere o backup de [uri], sem mudar nada no celular. */
    suspend fun read(uri: Uri): BackupReadResult

    /**
     * Troca os gastos, recorrentes e orçamentos do celular pelos de [contents] e pede a
     * sincronização (o que não estava na planilha é enviado).
     */
    suspend fun restore(contents: BackupContents)
}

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
