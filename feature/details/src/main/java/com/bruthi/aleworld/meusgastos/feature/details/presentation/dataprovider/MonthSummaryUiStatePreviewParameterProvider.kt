package com.bruthi.aleworld.meusgastos.feature.details.presentation.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.buildMonthSummary
import com.bruthi.aleworld.meusgastos.feature.details.presentation.MonthSummaryUiState
import java.math.BigDecimal
import java.time.YearMonth

/**
 * Resumos: com o mês anterior no celular (variação por Área) e orçamentos, só com o total do mês
 * anterior da planilha, com valores ocultos, sem gastos e carregando.
 */
class MonthSummaryUiStatePreviewParameterProvider : PreviewParameterProvider<MonthSummaryUiState> {
    private val december = YearMonth.of(2026, 12)
    private val november = YearMonth.of(2026, 11)

    private val decemberExpenses = listOf(
        expense(december, "412.30", DefaultCategories.FOOD, DefaultPaymentMethods.ACTIVOBANK),
        expense(december, "650.00", DefaultCategories.HOUSING, DefaultPaymentMethods.ACTIVOBANK),
        expense(december, "86.90", DefaultCategories.LEISURE, DefaultPaymentMethods.REVOLUT),
        expense(december, "35.99", DefaultCategories.COMMUNICATION, DefaultPaymentMethods.REVOLUT),
        expense(december, "120.00", DefaultCategories.GIFT, DefaultPaymentMethods.COVERFLEX),
    )
    private val novemberExpenses = listOf(
        expense(november, "368.00", DefaultCategories.FOOD, DefaultPaymentMethods.ACTIVOBANK),
        expense(november, "650.00", DefaultCategories.HOUSING, DefaultPaymentMethods.ACTIVOBANK),
        expense(november, "140.00", DefaultCategories.LEISURE, DefaultPaymentMethods.REVOLUT),
        expense(november, "35.99", DefaultCategories.COMMUNICATION, DefaultPaymentMethods.REVOLUT),
        expense(november, "60.00", DefaultCategories.TRANSPORT, DefaultPaymentMethods.REVOLUT),
    )

    override val values: Sequence<MonthSummaryUiState> = sequenceOf(
        MonthSummaryUiState(
            summary = buildMonthSummary(december, decemberExpenses, novemberExpenses),
            budgets = listOf(
                BudgetProgress(DefaultCategories.FOOD, BigDecimal("450"), BigDecimal("412.30")),
                BudgetProgress(DefaultCategories.LEISURE, BigDecimal("150"), BigDecimal("86.90")),
                BudgetProgress(DefaultCategories.GIFT, BigDecimal("100"), BigDecimal("120.00")),
            ),
        ),
        MonthSummaryUiState(
            summary = buildMonthSummary(december, decemberExpenses, null, BigDecimal("1180.50")),
        ),
        MonthSummaryUiState(
            summary = buildMonthSummary(december, decemberExpenses, novemberExpenses),
            hideAmounts = true,
        ),
        MonthSummaryUiState(summary = buildMonthSummary(december, emptyList(), null)),
        MonthSummaryUiState(),
    )

    private fun expense(
        month: YearMonth,
        amount: String,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod,
    ) = Expense(
        date = month.atDay(10),
        amount = BigDecimal(amount),
        paymentMethod = paymentMethod,
        category = category,
        place = "Local",
        description = "Descrição",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )
}
