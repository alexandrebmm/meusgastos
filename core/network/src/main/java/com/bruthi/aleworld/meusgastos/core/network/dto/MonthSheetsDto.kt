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
    /** Quais de [months] estão encerradas (finalizadas); null num script antigo. */
    val closed: List<String>? = null,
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

/** O mês está encerrado: não aceita linhas novas nem edições. */
const val ERROR_CODE_MONTH_CLOSED = "MONTH_CLOSED"

/** Ainda há ressarcimentos pendentes na aba do mês. */
const val ERROR_CODE_PENDING_REIMBURSEMENTS = "PENDING_REIMBURSEMENTS"

/** Só meses que já terminaram podem ser finalizados. */
const val ERROR_CODE_MONTH_NOT_PAST = "MONTH_NOT_PAST"

/**
 * POST que finaliza o mês: acrescenta a linha "encerrado" no fim da aba [month] (ex.:
 * "novembro/2026"). [token] é a senha da célula B2.
 */
data class CloseMonthRequest(
    val token: String,
    val month: String,
    val action: String = "closeMonth",
)

/** Resposta de [CloseMonthRequest]. */
data class CloseMonthResponse(
    val ok: Boolean,
    val error: String? = null,
    /**
     * [ERROR_CODE_UNAUTHORIZED], [ERROR_CODE_NOT_FOUND], [ERROR_CODE_MONTH_NOT_PAST],
     * [ERROR_CODE_PENDING_REIMBURSEMENTS] ou null.
     */
    val code: String? = null,
    /** Com [ERROR_CODE_PENDING_REIMBURSEMENTS]: quantos ressarcimentos estão pendentes. */
    val pending: Int? = null,
)
