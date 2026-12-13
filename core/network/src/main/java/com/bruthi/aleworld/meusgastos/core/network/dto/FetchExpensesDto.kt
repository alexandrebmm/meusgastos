package com.bruthi.aleworld.meusgastos.core.network.dto

/** Resposta do GET do Apps Script com as linhas de uma aba (mês) da planilha. */
data class FetchExpensesResponse(
    val ok: Boolean,
    /** Nome da aba lida, ex.: "novembro/2026". */
    val month: String? = null,
    val expenses: List<RemoteExpense>? = null,
    /** true se o mês foi finalizado (a aba tem a linha "encerrado"); null num script antigo. */
    val closed: Boolean? = null,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED] quando a senha (token) não bate com a célula B2. */
    val code: String? = null,
)

/**
 * Uma linha da planilha. Os campos são anuláveis porque a planilha pode ser editada à
 * mão; a validação acontece no mapeamento para a entidade do Room.
 */
data class RemoteExpense(
    /** ID da linha (coluna H, oculta); usado para editar o gasto. */
    val id: String? = null,
    /** Data no formato ISO (yyyy-MM-dd). */
    val date: String? = null,
    val amount: Double? = null,
    val paymentMethod: String? = null,
    val category: String? = null,
    val place: String? = null,
    val description: String? = null,
)
