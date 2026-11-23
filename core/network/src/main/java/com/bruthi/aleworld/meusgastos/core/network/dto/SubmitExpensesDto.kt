package com.bruthi.aleworld.meusgastos.core.network.dto

/** Cada item de [rows] é uma linha na ordem: Data, Valor, Forma, Área, Local, Descrição. */
data class SubmitExpensesRequest(
    val token: String,
    val month: String,
    val rows: List<List<String>>,
)

data class SubmitExpensesResponse(
    val ok: Boolean,
    val inserted: Int? = null,
    val error: String? = null,
)
