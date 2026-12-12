package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Esperando internet, enviando, com falha (com e sem pendentes) e parado. */
class SyncStatusBannerPreviewParameterProvider : PreviewParameterProvider<SyncStatus> {
    override val values: Sequence<SyncStatus> = sequenceOf(
        SyncStatus(pendingCount = 2, state = SyncState.WAITING),
        SyncStatus(pendingCount = 1, state = SyncState.RUNNING),
        SyncStatus(
            pendingCount = 3,
            state = SyncState.FAILED,
            error = AppError.WrongPasswordUpdateInSettings,
        ),
        SyncStatus(pendingCount = 0, state = SyncState.FAILED, error = AppError.NoConnection),
        SyncStatus(pendingCount = 1, state = SyncState.IDLE),
    )
}
