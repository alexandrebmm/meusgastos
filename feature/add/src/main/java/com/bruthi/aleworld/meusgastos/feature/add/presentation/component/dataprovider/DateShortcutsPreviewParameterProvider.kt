package com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import java.time.LocalDate
import java.time.YearMonth

/** Data escolhida e o "hoje" do preview (fixo, para o preview não mudar com o dia). */
data class DateShortcutsPreviewData(
    val date: LocalDate,
    val today: LocalDate,
    val allowedMonth: YearMonth? = null,
)

private val TODAY = LocalDate.of(2026, 12, 9)

/** Hoje, ontem, outra data e edição de um gasto de outro mês (sem "Hoje" e "Ontem"). */
class DateShortcutsPreviewParameterProvider : PreviewParameterProvider<DateShortcutsPreviewData> {
    override val values: Sequence<DateShortcutsPreviewData> = sequenceOf(
        DateShortcutsPreviewData(date = TODAY, today = TODAY),
        DateShortcutsPreviewData(date = TODAY.minusDays(1), today = TODAY),
        DateShortcutsPreviewData(date = LocalDate.of(2026, 12, 3), today = TODAY),
        DateShortcutsPreviewData(
            date = LocalDate.of(2026, 11, 20),
            today = TODAY,
            allowedMonth = YearMonth.of(2026, 11),
        ),
    )
}
