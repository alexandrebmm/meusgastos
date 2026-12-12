package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PendingReimbursement
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import java.math.BigDecimal
import java.time.LocalDate

data class PendingDebtsCardPreviewData(
    val debts: List<PersonDebt>,
    val hideAmounts: Boolean = false,
)

/** Exemplos de quem deve: um com tudo confirmado e outro com um valor a confirmar. */
val samplePendingDebts = listOf(
    PersonDebt(
        person = "Thiago",
        total = BigDecimal("5.25"),
        items = listOf(
            PendingReimbursement(1L, LocalDate.of(2026, 12, 3), "Uber", BigDecimal("2.00"), BigDecimal("4.00")),
            PendingReimbursement(2L, LocalDate.of(2026, 12, 5), "Pingo Doce", BigDecimal("3.25"), BigDecimal("6.50")),
        ),
    ),
    PersonDebt(
        person = "Maria",
        total = BigDecimal("6.00"),
        items = listOf(
            PendingReimbursement(3L, LocalDate.of(2026, 11, 28), "Café", BigDecimal("6.00"), BigDecimal("12.00")),
            PendingReimbursement(4L, LocalDate.of(2026, 11, 30), "Farmácia", null, BigDecimal("18.40")),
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
