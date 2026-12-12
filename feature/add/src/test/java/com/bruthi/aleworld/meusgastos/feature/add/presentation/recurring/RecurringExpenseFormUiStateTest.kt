package com.bruthi.aleworld.meusgastos.feature.add.presentation.recurring

import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurringExpenseFormUiStateTest {

    private val filled = RecurringExpenseFormUiState(
        dayText = "5",
        amountText = "650,00",
        paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
        category = DefaultCategories.HOUSING,
        place = "Senhorio",
        description = "Renda",
    )

    @Test
    fun `complete form is valid`() {
        assertTrue(filled.isFormValid)
    }

    @Test
    fun `day must be between 1 and 31`() {
        assertFalse(filled.copy(dayText = "0").isFormValid)
        assertFalse(filled.copy(dayText = "32").isFormValid)
        assertTrue(filled.copy(dayText = "32").isDayError)
        assertTrue(filled.copy(dayText = "31").isFormValid)
        assertFalse(filled.copy(dayText = "").isDayError)
    }

    @Test
    fun `launching automatically requires an amount`() {
        assertFalse(filled.copy(amountText = "").isFormValid)
        assertFalse(filled.copy(amountText = "0,00").isFormValid)
    }

    @Test
    fun `reminder may have no amount`() {
        val reminder = filled.copy(mode = RecurringMode.REMIND)

        assertTrue(reminder.copy(amountText = "").isFormValid)
        assertFalse(reminder.copy(amountText = "0,00").isFormValid)
    }

    @Test
    fun `place and description are required`() {
        assertFalse(filled.copy(place = " ").isFormValid)
        assertFalse(filled.copy(description = "").isFormValid)
    }
}
