package com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import java.time.LocalDate

/** Datas de exemplo para o preview do DatePickerField. */
class DatePickerFieldPreviewParameterProvider : PreviewParameterProvider<LocalDate> {
    override val values: Sequence<LocalDate> = sequenceOf(
        LocalDate.of(2026, 12, 6),
        LocalDate.of(2026, 1, 31),
    )
}
