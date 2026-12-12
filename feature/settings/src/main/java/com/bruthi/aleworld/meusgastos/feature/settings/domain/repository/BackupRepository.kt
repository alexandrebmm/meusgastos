package com.bruthi.aleworld.meusgastos.feature.settings.domain.repository

import android.net.Uri
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupExportResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupReadResult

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
