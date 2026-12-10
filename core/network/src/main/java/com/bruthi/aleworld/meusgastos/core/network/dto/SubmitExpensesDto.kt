package com.bruthi.aleworld.meusgastos.core.network.dto

/**
 * Cada item de [rows] é uma linha na ordem: Data, Valor, Forma, Área, Local, Descrição e ID
 * (gravado na coluna H, oculta).
 */
data class SubmitExpensesRequest(
    val token: String,
    val month: String,
    val rows: List<List<String>>,
)

data class SubmitExpensesResponse(
    val ok: Boolean,
    val inserted: Int? = null,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED] quando a senha (token) não bate com a célula B2. */
    val code: String? = null,
)
