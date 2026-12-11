package com.bruthi.aleworld.meusgastos.core.database

import java.time.LocalDate

/**
 * Local, Área, Forma e data de um gasto, para montar as sugestões de Local (ver
 * [ExpenseDao.observePlaceUsages]).
 */
data class PlaceUsageRow(
    val place: String,
    val category: String,
    val paymentMethod: String?,
    val date: LocalDate,
)
