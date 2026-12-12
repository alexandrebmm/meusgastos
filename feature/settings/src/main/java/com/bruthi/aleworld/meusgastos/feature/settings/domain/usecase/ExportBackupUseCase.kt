package com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase

import android.net.Uri
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupExportResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.repository.BackupRepository
import javax.inject.Inject

/** Grava o backup no arquivo [uri] criado pelo seletor do Android. */
class ExportBackupUseCase @Inject constructor(
    private val repository: BackupRepository,
) {
    suspend operator fun invoke(uri: Uri): BackupExportResult = repository.export(uri)
}
