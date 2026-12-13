package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Dados de uma linha da tela "Detalhes". */
data class MonthlyTotalRowPreviewData(
    val monthLabel: String,
    val total: String?,
    val isOnDevice: Boolean,
    val isSyncing: Boolean = false,
    val isClosed: Boolean = false,
    val canClose: Boolean = false,
)

/**
 * Mês do celular, mês do celular com o valor oculto, mês só na planilha (sem total, com
 * total e sincronizando), mês passado que pode ser finalizado e mês encerrado (no celular e
 * só na planilha).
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
        MonthlyTotalRowPreviewData(
            monthLabel = "Novembro/2026",
            total = "€ 2.345,67",
            isOnDevice = true,
            canClose = true,
        ),
        MonthlyTotalRowPreviewData(
            monthLabel = "Outubro/2026",
            total = "€ 1.987,65",
            isOnDevice = true,
            isClosed = true,
        ),
        MonthlyTotalRowPreviewData(
            monthLabel = "Setembro/2026",
            total = "€ 876,54",
            isOnDevice = false,
            isClosed = true,
        ),
    )
}
