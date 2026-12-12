package com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase

import android.net.Uri
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupReadResult
import com.bruthi.aleworld.meusgastos.feature.settings.domain.repository.BackupRepository
import javax.inject.Inject

/** Lê e confere o backup de [uri], sem mudar nada no celular. */
class ReadBackupUseCase @Inject constructor(
    private val repository: BackupRepository,
) {
    suspend operator fun invoke(uri: Uri): BackupReadResult = repository.read(uri)
}
