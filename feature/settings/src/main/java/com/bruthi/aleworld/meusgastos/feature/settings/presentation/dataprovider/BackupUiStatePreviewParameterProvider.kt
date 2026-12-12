package com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupContents
import com.bruthi.aleworld.meusgastos.feature.settings.domain.model.BackupSummary
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.BackupUiState
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.PendingImport
import java.time.LocalDateTime

/** Tela parada, trabalhando e com o popup de importar (com gastos não enviados). */
class BackupUiStatePreviewParameterProvider : PreviewParameterProvider<BackupUiState> {
    private val createdAt = LocalDateTime.of(2026, 12, 12, 1, 3)

    override val values: Sequence<BackupUiState> = sequenceOf(
        BackupUiState(),
        BackupUiState(isWorking = true),
        BackupUiState(
            pendingImport = PendingImport(
                contents = BackupContents(createdAt, emptyList(), emptyList(), emptyList()),
                summary = BackupSummary(createdAt, expenseCount = 234, recurringCount = 3, budgetCount = 2, unsentOnDevice = 2),
            ),
        ),
    )
}
