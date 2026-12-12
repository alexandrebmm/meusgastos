package com.bruthi.aleworld.meusgastos.feature.add.data.mapper

import com.bruthi.aleworld.meusgastos.core.data.mapper.byLowercaseName
import com.bruthi.aleworld.meusgastos.core.data.mapper.paymentMethodsByLowercaseName
import com.bruthi.aleworld.meusgastos.core.database.PlaceUsageRow
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaceSuggestionMappersTest {

    private val categories = DefaultCategories.all.byLowercaseName()
    private val paymentMethods = DefaultPaymentMethods.all.paymentMethodsByLowercaseName()

    @Test
    fun `same place with different case and spaces becomes one suggestion with the latest text`() {
        val suggestions = build(
            usage(" pingo doce ", day = 1),
            usage("Pingo Doce", day = 5),
            usage("PINGO DOCE", day = 3),
        )

        val suggestion = suggestions.single()
        assertEquals("Pingo Doce", suggestion.place)
        assertEquals(3, suggestion.useCount)
        assertEquals(LocalDate.of(2026, 12, 5), suggestion.lastUsed)
    }

    @Test
    fun `area and payment method are the most used with the place`() {
        val suggestion = build(
            usage("Pingo Doce", day = 1, category = "Alimentação", paymentMethod = "ActivoBank"),
            usage("Pingo Doce", day = 2, category = "alimentação", paymentMethod = "activobank"),
            usage("Pingo Doce", day = 9, category = "Lanche", paymentMethod = "Revolut"),
        ).single()

        assertEquals(DefaultCategories.FOOD, suggestion.category)
        assertEquals(DefaultPaymentMethods.ACTIVOBANK, suggestion.paymentMethod)
    }

    @Test
    fun `on a tie the most recent area and payment method win`() {
        val suggestion = build(
            usage("Uber", day = 1, category = "Lazer", paymentMethod = "Revolut"),
            usage("Uber", day = 8, category = "Transporte", paymentMethod = "ActivoBank"),
        ).single()

        assertEquals(DefaultCategories.TRANSPORT, suggestion.category)
        assertEquals(DefaultPaymentMethods.ACTIVOBANK, suggestion.paymentMethod)
    }

    @Test
    fun `area or payment method no longer in the lists are not suggested`() {
        val suggestion = build(
            usage("Loja", day = 1, category = "Área apagada", paymentMethod = null),
        ).single()

        assertNull(suggestion.category)
        assertNull(suggestion.paymentMethod)
    }

    @Test
    fun `reimbursement and blank places are ignored`() {
        val suggestions = build(
            usage("ressarcimento Thiago", day = 1),
            usage("Ressarcimento Maria", day = 2),
            usage("  ", day = 3),
            usage("Fnac", day = 4),
        )

        assertEquals(listOf("Fnac"), suggestions.map { it.place })
    }

    @Test
    fun `suggestions go from the most used to the least used, then the most recent`() {
        val suggestions = build(
            usage("A", day = 1),
            usage("B", day = 2),
            usage("B", day = 3),
            usage("C", day = 9),
        )

        assertEquals(listOf("B", "C", "A"), suggestions.map { it.place })
    }

    private fun build(vararg usages: PlaceUsageRow) =
        buildPlaceSuggestions(usages.toList(), categories, paymentMethods)

    private fun usage(
        place: String,
        day: Int,
        category: String = "Alimentação",
        paymentMethod: String? = "ActivoBank",
    ) = PlaceUsageRow(
        place = place,
        category = category,
        paymentMethod = paymentMethod,
        date = LocalDate.of(2026, 12, day),
    )
}
