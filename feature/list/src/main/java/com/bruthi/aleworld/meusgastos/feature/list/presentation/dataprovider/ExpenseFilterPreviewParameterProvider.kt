package com.bruthi.aleworld.meusgastos.feature.list.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.list.domain.model.ExpenseFilter

/** Nada marcado, só Áreas marcadas, Formas e Áreas marcadas e "Ver ressarcimentos". */
class ExpenseFilterPreviewParameterProvider : PreviewParameterProvider<ExpenseFilter> {
    override val values: Sequence<ExpenseFilter> = sequenceOf(
        ExpenseFilter(),
        ExpenseFilter(
            categories = setOf(DefaultCategories.LEISURE.name, DefaultCategories.TRAVEL.name),
        ),
        ExpenseFilter(
            paymentMethods = setOf(DefaultPaymentMethods.ACTIVOBANK.name, DefaultPaymentMethods.REVOLUT.name),
            categories = setOf(DefaultCategories.FOOD.name),
        ),
        ExpenseFilter(showReimbursements = true),
    )
}
