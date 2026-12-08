package com.bruthi.aleworld.meusgastos.feature.list.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.list.ExpenseDetailState

/**
 * Gasto comum (só "Fechar") e ressarcimento: vazio, preenchido, salvando e com erro.
 */
class ExpenseDetailStatePreviewParameterProvider : PreviewParameterProvider<ExpenseDetailState> {
    private val reimbursement = SampleExpenses.all[2]

    override val values: Sequence<ExpenseDetailState> = sequenceOf(
        ExpenseDetailState(expense = SampleExpenses.all[0]),
        ExpenseDetailState(expense = reimbursement),
        ExpenseDetailState(
            expense = reimbursement,
            amountText = "44,95",
            paymentMethod = PaymentMethod.REVOLUT,
        ),
        ExpenseDetailState(
            expense = reimbursement,
            amountText = "44,95",
            paymentMethod = PaymentMethod.REVOLUT,
            isSaving = true,
        ),
        ExpenseDetailState(
            expense = reimbursement,
            amountText = "44,95",
            paymentMethod = PaymentMethod.REVOLUT,
            errorMessage = "Sem conexão com a planilha. Tente de novo.",
        ),
    )
}
