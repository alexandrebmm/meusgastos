package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring.RecurringExpenseFormUiState

/** Formulário: novo vazio, editando (lançar sozinho), lembrete sem valor, dia inválido e excluir. */
class RecurringExpenseFormUiStatePreviewParameterProvider :
    PreviewParameterProvider<RecurringExpenseFormUiState> {

    private val base = RecurringExpenseFormUiState(
        paymentMethods = DefaultPaymentMethods.all,
        categories = DefaultCategories.all,
        paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
    )

    override val values: Sequence<RecurringExpenseFormUiState> = sequenceOf(
        base,
        base.copy(
            id = 1L,
            dayText = "1",
            amountText = "650,00",
            category = DefaultCategories.HOUSING,
            place = "Senhorio",
            description = "Renda",
        ),
        base.copy(
            id = 3L,
            mode = RecurringMode.REMIND,
            dayText = "31",
            category = DefaultCategories.HOUSING,
            place = "EDP",
            description = "Luz",
        ),
        base.copy(dayText = "45"),
        base.copy(id = 1L, dayText = "1", place = "Senhorio", showDeleteConfirmation = true),
    )
}
