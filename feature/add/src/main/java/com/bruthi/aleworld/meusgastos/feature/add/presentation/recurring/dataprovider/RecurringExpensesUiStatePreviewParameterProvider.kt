package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.RecurringExpensesUiState
import java.math.BigDecimal

/** Lista: com itens (lançar e lembrar, com e sem valor), vazia e carregando. */
class RecurringExpensesUiStatePreviewParameterProvider : PreviewParameterProvider<RecurringExpensesUiState> {
    override val values: Sequence<RecurringExpensesUiState> = sequenceOf(
        RecurringExpensesUiState(
            items = listOf(
                RecurringExpense(
                    id = 1L,
                    dayOfMonth = 1,
                    amount = BigDecimal("650.00"),
                    paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
                    category = DefaultCategories.HOUSING,
                    place = "Senhorio",
                    description = "Renda",
                    mode = RecurringMode.AUTO,
                ),
                RecurringExpense(
                    id = 2L,
                    dayOfMonth = 8,
                    amount = BigDecimal("35.99"),
                    paymentMethod = DefaultPaymentMethods.REVOLUT,
                    category = DefaultCategories.COMMUNICATION,
                    place = "MEO",
                    description = "Internet e TV",
                    mode = RecurringMode.AUTO,
                ),
                RecurringExpense(
                    id = 3L,
                    dayOfMonth = 20,
                    amount = null,
                    paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
                    category = DefaultCategories.HOUSING,
                    place = "EDP",
                    description = "Luz",
                    mode = RecurringMode.REMIND,
                ),
            ),
        ),
        RecurringExpensesUiState(items = emptyList()),
        RecurringExpensesUiState(items = null),
    )
}
