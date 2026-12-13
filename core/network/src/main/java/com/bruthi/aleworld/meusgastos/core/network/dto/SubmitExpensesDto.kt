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
    /**
     * IDs (números inteiros, coluna H) que a planilha deu às linhas gravadas, na mesma
     * ordem de [SubmitExpensesRequest.rows].
     */
    val ids: List<String>? = null,
    val error: String? = null,
    /**
     * [ERROR_CODE_UNAUTHORIZED] quando a senha (token) não bate com a célula B2, ou
     * [ERROR_CODE_MONTH_CLOSED] quando o mês está encerrado.
     */
    val code: String? = null,
)
