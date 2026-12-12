package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SyncStatus
import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Um ressarcimento cuja linha sumiu da planilha e duas remoções de Forma recusadas. */
class RejectedOperationsBannerPreviewParameterProvider : PreviewParameterProvider<SyncStatus> {
    override val values: Sequence<SyncStatus> = sequenceOf(
        SyncStatus(failedOperationCount = 1, failedOperationError = AppError.ReimbursementRowNotFound),
        SyncStatus(
            failedOperationCount = 2,
            failedOperationError = AppError.PaymentMethodsInUse(listOf("Revolut", "Dinheiro")),
        ),
    )
}
