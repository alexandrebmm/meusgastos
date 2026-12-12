package com.bruthi.aleworld.meusgastos.feature.add.presentation.add.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.AddExpenseUiState
import java.time.LocalDate

/** Estados da tela de adicionar: inicial, preenchido (com ressarcimento), com erros e salvando. */
class AddExpenseUiStatePreviewParameterProvider : PreviewParameterProvider<AddExpenseUiState> {
    private val date = LocalDate.of(2026, 12, 6)

    override val values: Sequence<AddExpenseUiState> = sequenceOf(
        AddExpenseUiState(
            date = date,
            paymentMethods = DefaultPaymentMethods.all,
            categories = DefaultCategories.all,
            paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
        ),
        AddExpenseUiState(
            date = date,
            paymentMethods = DefaultPaymentMethods.all,
            categories = DefaultCategories.all,
            amountText = "13,56",
            paymentMethod = DefaultPaymentMethods.COVERFLEX,
            category = DefaultCategories.FOOD,
            place = "Pingo Doce",
            description = "Compras da semana",
            requiresReimbursement = true,
            reimbursementPerson = "Maria",
        ),
        AddExpenseUiState(
            date = date,
            paymentMethods = DefaultPaymentMethods.all,
            categories = DefaultCategories.all,
            amountText = "0",
            paymentMethod = null,
            amountError = uiText(R.string.error_invalid_amount),
            paymentMethodError = uiText(R.string.error_select_payment_method),
            categoryError = uiText(R.string.error_select_category),
        ),
        AddExpenseUiState(
            date = date,
            paymentMethods = DefaultPaymentMethods.all,
            categories = DefaultCategories.all,
            amountText = "25,00",
            paymentMethod = DefaultPaymentMethods.REVOLUT,
            category = DefaultCategories.GIFT,
            place = "Fnac",
            description = "Livro",
            isSaving = true,
        ),
    )
}
