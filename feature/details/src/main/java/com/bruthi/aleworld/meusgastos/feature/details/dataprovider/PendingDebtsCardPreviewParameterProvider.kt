package com.bruthi.aleworld.meusgastos.feature.details.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.PendingReimbursement
import com.bruthi.aleworld.meusgastos.core.model.PersonDebt
import java.math.BigDecimal
import java.time.LocalDate

data class PendingDebtsCardPreviewData(
    val debts: List<PersonDebt>,
    val hideAmounts: Boolean = false,
)

/** Exemplos de quem deve: duas pessoas (uma com item sem valor). */
val samplePendingDebts = listOf(
    PersonDebt(
        person = "Thiago",
        total = BigDecimal("45.30"),
        items = listOf(
            PendingReimbursement(1L, LocalDate.of(2026, 12, 3), "Uber", BigDecimal("25.30")),
            PendingReimbursement(2L, LocalDate.of(2026, 12, 5), "Pingo Doce", BigDecimal("20.00")),
        ),
    ),
    PersonDebt(
        person = "Maria",
        total = BigDecimal("12.00"),
        items = listOf(
            PendingReimbursement(3L, LocalDate.of(2026, 11, 28), "Café", BigDecimal("12.00")),
            PendingReimbursement(4L, LocalDate.of(2026, 11, 30), "Farmácia", null),
        ),
    ),
)

/** Cartão "A receber": com valores e com valores ocultos. */
class PendingDebtsCardPreviewParameterProvider : PreviewParameterProvider<PendingDebtsCardPreviewData> {
    override val values: Sequence<PendingDebtsCardPreviewData> = sequenceOf(
        PendingDebtsCardPreviewData(samplePendingDebts),
        PendingDebtsCardPreviewData(samplePendingDebts, hideAmounts = true),
    )
}
