package com.bruthi.aleworld.meusgastos.feature.add

import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class AddExpenseUiStateTest {

    @Test
    fun `shortcut categories are the 5 default ones in the defined order`() {
        val state = AddExpenseUiState(categories = DefaultCategories.all)

        assertEquals(
            listOf("Alimentação", "Lazer", "Outro", "Moradia", "Transporte"),
            state.shortcutCategories.map { it.name },
        )
    }

    @Test
    fun `ordered categories keep the shortcuts first and then the others in sheet order`() {
        val state = AddExpenseUiState(categories = DefaultCategories.all)

        val ordered = state.orderedCategories

        assertEquals(DefaultCategories.all.size, ordered.size)
        assertEquals(state.shortcutCategories, ordered.take(5))
        assertEquals(
            DefaultCategories.all.filterNot { it in state.shortcutCategories },
            ordered.drop(5),
        )
    }

    @Test
    fun `shortcuts missing from the user list are ignored`() {
        val pets = ExpenseCategory("Pets", 0xFF8E7CC3, 0xFFFFFFFF)
        val state = AddExpenseUiState(categories = listOf(pets, DefaultCategories.LEISURE))

        assertEquals(listOf(DefaultCategories.LEISURE), state.shortcutCategories)
        assertEquals(listOf(DefaultCategories.LEISURE, pets), state.orderedCategories)
    }
}
