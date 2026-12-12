package com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion
import java.time.LocalDate

/** Sugestões de Local: várias (uma delas sem Área e Forma) e uma só, com nome longo. */
class PlaceSuggestionListPreviewParameterProvider : PreviewParameterProvider<List<PlaceSuggestion>> {
    private val date = LocalDate.of(2026, 12, 6)

    override val values: Sequence<List<PlaceSuggestion>> = sequenceOf(
        listOf(
            PlaceSuggestion(
                place = "Pingo Doce",
                category = DefaultCategories.FOOD,
                paymentMethod = DefaultPaymentMethods.ACTIVOBANK,
                useCount = 12,
                lastUsed = date,
            ),
            PlaceSuggestion(
                place = "Pastelaria Doce Lar",
                category = DefaultCategories.SNACK,
                paymentMethod = DefaultPaymentMethods.REVOLUT,
                useCount = 3,
                lastUsed = date.minusDays(4),
            ),
            PlaceSuggestion(
                place = "Pingo Doce Online",
                category = null,
                paymentMethod = null,
                useCount = 1,
                lastUsed = date.minusDays(30),
            ),
        ),
        listOf(
            PlaceSuggestion(
                place = "Centro Comercial Colombo - loja de eletrodomésticos",
                category = DefaultCategories.OBJECTS,
                paymentMethod = DefaultPaymentMethods.COVERFLEX,
                useCount = 2,
                lastUsed = date,
            ),
        ),
    )
}
