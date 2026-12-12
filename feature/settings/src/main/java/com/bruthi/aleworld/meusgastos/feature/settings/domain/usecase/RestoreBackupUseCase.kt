package com.bruthi.aleworld.meusgastos.feature.settings.domain.usecase

import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import com.bruthi.aleworld.meusgastos.feature.settings.domain.repository.BackupRepository
import javax.inject.Inject

/** Troca os dados do celular pelos do backup e pede a sincronização. */
class RestoreBackupUseCase @Inject constructor(
    private val repository: BackupRepository,
) {
    suspend operator fun invoke(contents: BackupContents) = repository.restore(contents)
}
