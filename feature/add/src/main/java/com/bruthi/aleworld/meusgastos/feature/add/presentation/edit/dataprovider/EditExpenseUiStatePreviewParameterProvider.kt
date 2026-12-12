package com.bruthi.aleworld.meusgastos.feature.add.presentation.edit.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.AddExpenseUiState
import com.bruthi.aleworld.meusgastos.feature.add.presentation.edit.EditExpenseUiState
import java.time.LocalDate
import java.time.YearMonth

/** Editando um gasto, carregando e gasto não encontrado. */
class EditExpenseUiStatePreviewParameterProvider : PreviewParameterProvider<EditExpenseUiState> {
    override val values: Sequence<EditExpenseUiState> = sequenceOf(
        EditExpenseUiState(
            isLoading = false,
            month = YearMonth.of(2026, 11),
            form = AddExpenseUiState(
                date = LocalDate.of(2026, 11, 20),
                amountText = "13,56",
                paymentMethods = DefaultPaymentMethods.all,
                paymentMethod = DefaultPaymentMethods.REVOLUT,
                categories = DefaultCategories.all,
                category = DefaultCategories.FOOD,
                place = "Pingo Doce",
                description = "Compras da semana",
            ),
        ),
        EditExpenseUiState(isLoading = true),
        EditExpenseUiState(isLoading = false, notFound = true),
    )
}
