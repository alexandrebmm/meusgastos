package com.bruthi.aleworld.meusgastos.feature.add.presentation.add

import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddExpenseUiStateTest {

    @Test
    fun `shortcut categories are the 3 default ones in the defined order`() {
        val state = AddExpenseUiState(categories = DefaultCategories.all)

        assertEquals(
            listOf("Alimentação", "Moradia", "Transporte"),
            state.shortcutCategories.map { it.name },
        )
    }

    @Test
    fun `ordered categories keep the shortcuts first and then the others in sheet order`() {
        val state = AddExpenseUiState(categories = DefaultCategories.all)

        val ordered = state.orderedCategories

        assertEquals(DefaultCategories.all.size, ordered.size)
        assertEquals(state.shortcutCategories, ordered.take(3))
        assertEquals(
            DefaultCategories.all.filterNot { it in state.shortcutCategories },
            ordered.drop(3),
        )
    }

    @Test
    fun `shortcuts missing from the user list are ignored`() {
        val pets = ExpenseCategory("Pets", 0xFF8E7CC3, 0xFFFFFFFF)
        val state = AddExpenseUiState(categories = listOf(pets, DefaultCategories.TRANSPORT))

        assertEquals(listOf(DefaultCategories.TRANSPORT), state.shortcutCategories)
        assertEquals(listOf(DefaultCategories.TRANSPORT, pets), state.orderedCategories)
    }

    @Test
    fun `collapsed categories show the shortcuts while none outside them is chosen`() {
        val noChoice = AddExpenseUiState(categories = DefaultCategories.all)
        val shortcutChosen = noChoice.copy(category = DefaultCategories.TRANSPORT)

        assertEquals(noChoice.shortcutCategories, noChoice.collapsedCategories)
        assertEquals(noChoice.shortcutCategories, shortcutChosen.collapsedCategories)
    }

    @Test
    fun `a chosen category outside the shortcuts takes the place of the last one`() {
        val state = AddExpenseUiState(categories = DefaultCategories.all, category = DefaultCategories.LEISURE)

        assertEquals(
            listOf(DefaultCategories.FOOD, DefaultCategories.HOUSING, DefaultCategories.LEISURE),
            state.collapsedCategories,
        )
    }

    @Test
    fun `a chosen payment method outside the shortcuts takes the place of the last one`() {
        val all = DefaultPaymentMethods.all
        val noChoice = AddExpenseUiState(paymentMethods = all)

        assertEquals(all.take(3), noChoice.collapsedPaymentMethods)
        assertEquals(all.take(3), noChoice.copy(paymentMethod = all[2]).collapsedPaymentMethods)
        assertEquals(
            listOf(all[0], all[1], DefaultPaymentMethods.MONTEPIO),
            noChoice.copy(paymentMethod = DefaultPaymentMethods.MONTEPIO).collapsedPaymentMethods,
        )
    }

    @Test
    fun `payment method shortcuts are the first three of the list`() {
        val state = AddExpenseUiState(paymentMethods = DefaultPaymentMethods.all)

        assertEquals(DefaultPaymentMethods.all.take(3), state.shortcutPaymentMethods)
        assertEquals(
            DefaultPaymentMethods.all.take(2),
            AddExpenseUiState(paymentMethods = DefaultPaymentMethods.all.take(2)).shortcutPaymentMethods,
        )
    }

    @Test
    fun `place suggestions starting with the text come before the ones that only contain it`() {
        val state = typing("doce", suggestions("Pastelaria Doce Lar", "Doces da Avó", "Fnac"))

        assertEquals(
            listOf("Doces da Avó", "Pastelaria Doce Lar"),
            state.matchingPlaceSuggestions.map { it.place },
        )
    }

    @Test
    fun `place suggestions ignore case and accents`() {
        val state = typing("ACOUGUE", suggestions("Açougue Central"))

        assertEquals(listOf("Açougue Central"), state.matchingPlaceSuggestions.map { it.place })
    }

    @Test
    fun `place suggestions are limited`() {
        val state = typing("loja", suggestions("Loja 1", "Loja 2", "Loja 3", "Loja 4", "Loja 5"))

        assertEquals(MAX_PLACE_SUGGESTIONS, state.matchingPlaceSuggestions.size)
    }

    @Test
    fun `no place suggestions with empty text or before typing`() {
        val all = suggestions("Fnac")

        assertTrue(typing("  ", all).matchingPlaceSuggestions.isEmpty())
        assertTrue(
            AddExpenseUiState(place = "Fn", placeSuggestions = all).matchingPlaceSuggestions.isEmpty(),
        )
    }

    @Test
    fun `suggestion is hidden when place, area and payment method are already the same`() {
        val fnac = suggestions("Fnac").single()
            .copy(category = DefaultCategories.GIFT, paymentMethod = DefaultPaymentMethods.REVOLUT)
        val typed = typing("fnac", listOf(fnac))

        assertEquals(listOf(fnac), typed.matchingPlaceSuggestions)
        assertTrue(
            typed.copy(category = DefaultCategories.GIFT, paymentMethod = DefaultPaymentMethods.REVOLUT)
                .matchingPlaceSuggestions
                .isEmpty(),
        )
    }

    private fun typing(place: String, suggestions: List<PlaceSuggestion>) =
        AddExpenseUiState(place = place, placeSuggestions = suggestions, showPlaceSuggestions = true)

    private fun suggestions(vararg places: String): List<PlaceSuggestion> =
        places.map { place ->
            PlaceSuggestion(
                place = place,
                category = null,
                paymentMethod = null,
                useCount = 1,
                lastUsed = LocalDate.of(2026, 12, 1),
            )
        }
}
