package com.bruthi.aleworld.meusgastos.feature.add.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import java.time.LocalDate

/** Data escolhida e o "hoje" do preview (fixo, para o preview não mudar com o dia). */
data class DateShortcutsPreviewData(
    val date: LocalDate,
    val today: LocalDate,
)

private val TODAY = LocalDate.of(2026, 12, 9)

/** Hoje, ontem e outra data. */
class DateShortcutsPreviewParameterProvider : PreviewParameterProvider<DateShortcutsPreviewData> {
    override val values: Sequence<DateShortcutsPreviewData> = sequenceOf(
        DateShortcutsPreviewData(date = TODAY, today = TODAY),
        DateShortcutsPreviewData(date = TODAY.minusDays(1), today = TODAY),
        DateShortcutsPreviewData(date = LocalDate.of(2026, 12, 3), today = TODAY),
    )
}
