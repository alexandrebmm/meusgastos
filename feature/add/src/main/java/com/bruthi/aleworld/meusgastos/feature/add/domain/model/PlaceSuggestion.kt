package com.bruthi.aleworld.meusgastos.feature.add.domain.model

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.time.LocalDate

/**
 * Um Local já usado em algum gasto, sugerido ao digitar o Local na tela de adicionar.
 *
 * [category] e [paymentMethod] são a Área e a Forma mais usadas com esse Local (no empate,
 * a do gasto mais recente); ficam null se não estiverem mais nas listas das Configurações.
 * [useCount] é quantos gastos usaram o Local e [lastUsed] a data do mais recente.
 */
data class PlaceSuggestion(
    val place: String,
    val category: ExpenseCategory?,
    val paymentMethod: PaymentMethod?,
    val useCount: Int,
    val lastUsed: LocalDate,
)
