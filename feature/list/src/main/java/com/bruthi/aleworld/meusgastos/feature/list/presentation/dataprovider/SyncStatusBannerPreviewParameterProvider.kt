package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncState
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus

/** Esperando internet, enviando, com falha (com e sem pendentes) e parado. */
class SyncStatusBannerPreviewParameterProvider : PreviewParameterProvider<SyncStatus> {
    override val values: Sequence<SyncStatus> = sequenceOf(
        SyncStatus(pendingCount = 2, state = SyncState.WAITING),
        SyncStatus(pendingCount = 1, state = SyncState.RUNNING),
        SyncStatus(
            pendingCount = 3,
            state = SyncState.FAILED,
            errorMessage = "A senha salva no app não confere com a da planilha. Atualize-a nas Configurações.",
        ),
        SyncStatus(pendingCount = 0, state = SyncState.FAILED, errorMessage = "Sem conexão com a planilha. Tente de novo."),
        SyncStatus(pendingCount = 1, state = SyncState.IDLE),
    )
}
