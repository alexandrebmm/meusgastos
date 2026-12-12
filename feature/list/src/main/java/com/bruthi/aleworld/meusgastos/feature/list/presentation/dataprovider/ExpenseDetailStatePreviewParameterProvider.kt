package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import com.bruthi.aleworld.meusgastos.feature.list.presentation.ExpenseDetailState
import java.math.BigDecimal

/**
 * Gasto comum (só "Fechar") e ressarcimento: vazio com sugestão, preenchido, salvando e
 * com erro.
 */
class ExpenseDetailStatePreviewParameterProvider : PreviewParameterProvider<ExpenseDetailState> {
    private val reimbursement = SampleExpenses.all[2]

    override val values: Sequence<ExpenseDetailState> = sequenceOf(
        ExpenseDetailState(expense = SampleExpenses.all[0]),
        ExpenseDetailState(expense = reimbursement, suggestedAmount = BigDecimal("44.95")),
        ExpenseDetailState(
            expense = reimbursement,
            amountText = "44,95",
            paymentMethod = DefaultPaymentMethods.REVOLUT,
        ),
        ExpenseDetailState(
            expense = reimbursement,
            amountText = "44,95",
            paymentMethod = DefaultPaymentMethods.REVOLUT,
            isSaving = true,
        ),
        ExpenseDetailState(
            expense = reimbursement,
            amountText = "44,95",
            paymentMethod = DefaultPaymentMethods.REVOLUT,
            errorMessage = AppError.NoConnection.toUiText(),
        ),
    )
}
