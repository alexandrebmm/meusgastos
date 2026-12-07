package com.bruthi.aleworld.meusgastos.feature.add.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.add.AddExpenseUiState
import java.time.LocalDate

/** Estados da tela de adicionar: inicial, preenchido (com ressarcimento), com erros e salvando. */
class AddExpenseUiStatePreviewParameterProvider : PreviewParameterProvider<AddExpenseUiState> {
    private val date = LocalDate.of(2026, 12, 6)

    override val values: Sequence<AddExpenseUiState> = sequenceOf(
        AddExpenseUiState(date = date),
        AddExpenseUiState(
            date = date,
            amountText = "13,56",
            paymentMethod = PaymentMethod.COVERFLEX,
            category = ExpenseCategory.ALIMENTACAO,
            place = "Pingo Doce",
            description = "Compras da semana",
            requiresReimbursement = true,
            reimbursementPerson = "Maria",
        ),
        AddExpenseUiState(
            date = date,
            amountText = "0",
            paymentMethod = null,
            amountError = "Informe um valor válido",
            paymentMethodError = "Selecione a forma de pagamento",
            categoryError = "Selecione a área",
        ),
        AddExpenseUiState(
            date = date,
            amountText = "25,00",
            paymentMethod = PaymentMethod.REVOLUT,
            category = ExpenseCategory.PRESENTE,
            place = "Fnac",
            description = "Livro",
            isSaving = true,
        ),
    )
}
