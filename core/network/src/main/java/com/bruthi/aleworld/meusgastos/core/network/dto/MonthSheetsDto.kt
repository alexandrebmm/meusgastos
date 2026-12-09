package com.bruthi.aleworld.meusgastos.core.network.dto

/** POST que lista os nomes das abas dos meses. [token] é a senha da célula B2. */
data class GetMonthSheetsRequest(
    val token: String,
    val action: String = "getMonthSheets",
)

/** Resposta de [GetMonthSheetsRequest]. */
data class MonthSheetsResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED] ou null. */
    val code: String? = null,
    /** Nomes das abas dos meses, em minúsculas (ex.: "dezembro/2026"). */
    val months: List<String>? = null,
)

/**
 * POST que lê só o total de uma aba de mês (célula B1, mesclada com C1). [month] é o nome
 * da aba (ex.: "dezembro/2026"); [token] é a senha da célula B2.
 */
data class GetMonthTotalRequest(
    val token: String,
    val month: String,
    val action: String = "getMonthTotal",
)

/** Resposta de [GetMonthTotalRequest]. */
data class MonthTotalResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED], [ERROR_CODE_NOT_FOUND] ou null. */
    val code: String? = null,
    val month: String? = null,
    /** Total com duas casas e ponto decimal ("1234.56"); null com a célula vazia. */
    val total: String? = null,
)
