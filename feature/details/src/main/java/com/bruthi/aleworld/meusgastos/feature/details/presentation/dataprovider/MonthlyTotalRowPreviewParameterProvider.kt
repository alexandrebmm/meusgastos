package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma linha da tela "Detalhes". */
data class MonthlyTotalRowPreviewData(
    val monthLabel: String,
    val total: String?,
    val isOnDevice: Boolean,
    val isSyncing: Boolean = false,
)

/**
 * Mês do celular, mês do celular com o valor oculto, mês só na planilha (sem total, com
 * total e sincronizando).
 */
class MonthlyTotalRowPreviewParameterProvider : PreviewParameterProvider<MonthlyTotalRowPreviewData> {
    override val values: Sequence<MonthlyTotalRowPreviewData> = sequenceOf(
        MonthlyTotalRowPreviewData(monthLabel = "Janeiro/2026", total = "€ 1.234,56", isOnDevice = true),
        MonthlyTotalRowPreviewData(monthLabel = "Fevereiro/2026", total = "€ •,••", isOnDevice = true),
        MonthlyTotalRowPreviewData(monthLabel = "Março/2025", total = null, isOnDevice = false),
        MonthlyTotalRowPreviewData(monthLabel = "Abril/2025", total = "€ 987,65", isOnDevice = false),
        MonthlyTotalRowPreviewData(
            monthLabel = "Maio/2025",
            total = null,
            isOnDevice = false,
            isSyncing = true,
        ),
    )
}
