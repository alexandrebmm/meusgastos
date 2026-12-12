package com.bruthi.aleworld.meusgastos.feature.add.data.mapper

import com.bruthi.aleworld.meusgastos.core.database.PlaceUsageRow
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.isReimbursementPlace
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.PlaceSuggestion

/**
 * Junta os usos de cada Local (sem diferenciar maiúsculas nem espaços nas pontas) numa
 * sugestão:
 * - o texto é o do gasto mais recente;
 * - Área e Forma são as mais usadas com o Local; no empate, vale a do gasto mais recente.
 *   Só entram se existirem em [categories] / [paymentMethods] (pelo nome em minúsculas);
 * - linhas de ressarcimento ("ressarcimento <nome>") ficam de fora.
 *
 * [usages] pode vir em qualquer ordem. O resultado vai do Local mais usado para o menos
 * usado e, no empate, do usado mais recentemente.
 */
fun buildPlaceSuggestions(
    usages: List<PlaceUsageRow>,
    categories: Map<String, ExpenseCategory>,
    paymentMethods: Map<String, PaymentMethod>,
): List<PlaceSuggestion> =
    usages
        .filterNot { it.place.isBlank() || isReimbursementPlace(it.place) }
        .sortedByDescending { it.date }
        .groupBy { it.place.trim().lowercase() }
        .values
        .map { rows ->
            val mostRecent = rows.first()
            PlaceSuggestion(
                place = mostRecent.place.trim(),
                category = rows.mostUsed { it.category }?.let { categories[it] },
                paymentMethod = rows.mostUsed { it.paymentMethod }?.let { paymentMethods[it] },
                useCount = rows.size,
                lastUsed = mostRecent.date,
            )
        }
        .sortedWith(
            compareByDescending<PlaceSuggestion> { it.useCount }.thenByDescending { it.lastUsed },
        )

/**
 * O valor (em minúsculas, sem espaços nas pontas) que mais aparece em [selector]; vazios
 * não contam. No empate, o primeiro da lista (a lista vem do mais recente para o mais antigo).
 */
private fun List<PlaceUsageRow>.mostUsed(selector: (PlaceUsageRow) -> String?): String? {
    val values = mapNotNull { selector(it)?.trim()?.lowercase()?.takeIf(String::isNotEmpty) }
    val counts = values.groupingBy { it }.eachCount()
    // maxByOrNull devolve o primeiro entre os empatados: o mais recente.
    return values.maxByOrNull { counts.getValue(it) }
}
