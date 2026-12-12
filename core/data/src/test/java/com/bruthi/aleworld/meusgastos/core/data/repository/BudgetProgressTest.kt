package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.BudgetLevel
import com.bruthi.aleworld.meusgastos.core.model.BudgetProgress
import com.bruthi.aleworld.meusgastos.core.model.CategoryBudget
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetProgressTest {

    @Test
    fun `spent is the sum of the area in the month, ignoring case and expenses without amount`() {
        val progress = budgetProgress(
            budgets = listOf(CategoryBudget("alimentação", BigDecimal("400"))),
            categories = DefaultCategories.all,
            expenses = listOf(
                expense("300", DefaultCategories.FOOD),
                expense("44", DefaultCategories.FOOD),
                expense(null, DefaultCategories.FOOD),
                expense("99", DefaultCategories.LEISURE),
            ),
        ).single()

        assertEquals(DefaultCategories.FOOD, progress.category)
        assertEquals(BigDecimal("344"), progress.spent)
        assertEquals(86, progress.percent)
        assertEquals(BudgetLevel.WARNING, progress.level)
        assertEquals(BigDecimal("56"), progress.remaining)
    }

    @Test
    fun `area without expenses has zero spent and budgets of removed areas are ignored`() {
        val progress = budgetProgress(
            budgets = listOf(
                CategoryBudget("Lazer", BigDecimal("100")),
                CategoryBudget("Área apagada", BigDecimal("50")),
            ),
            categories = DefaultCategories.all,
            expenses = emptyList(),
        )

        assertEquals(listOf(DefaultCategories.LEISURE), progress.map { it.category })
        assertEquals(BigDecimal.ZERO, progress.single().spent)
        assertEquals(BudgetLevel.OK, progress.single().level)
    }

    @Test
    fun `levels change at 80 percent and above the limit`() {
        fun level(spent: String) =
            BudgetProgress(DefaultCategories.FOOD, BigDecimal("100"), BigDecimal(spent)).level

        assertEquals(BudgetLevel.OK, level("79"))
        assertEquals(BudgetLevel.WARNING, level("80"))
        assertEquals(BudgetLevel.WARNING, level("100"))
        assertEquals(BudgetLevel.EXCEEDED, level("100.01"))
    }

    @Test
    fun `fraction stays between 0 and 1`() {
        val over = BudgetProgress(DefaultCategories.FOOD, BigDecimal("100"), BigDecimal("150"))

        assertEquals(1f, over.fraction)
        assertEquals(150, over.percent)
    }

    private fun expense(amount: String?, category: ExpenseCategory) = Expense(
        date = LocalDate.of(2026, 12, 5),
        amount = amount?.let { BigDecimal(it) },
        paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
        category = category,
        place = "Local",
        description = "Descrição",
        requiresReimbursement = false,
        reimbursementPerson = null,
    )
}
