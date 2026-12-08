package com.bruthi.aleworld.meusgastos.core.network.dto

/** Resposta do GET do Apps Script com as linhas de uma aba (mês) da planilha. */
data class FetchExpensesResponse(
    val ok: Boolean,
    /** Nome da aba lida, ex.: "novembro/2026". */
    val month: String? = null,
    val expenses: List<RemoteExpense>? = null,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED] quando a senha (token) não bate com a célula B3. */
    val code: String? = null,
)

/**
 * Uma linha da planilha. Os campos são anuláveis porque a planilha pode ser editada à
 * mão; a validação acontece no mapeamento para a entidade do Room.
 */
data class RemoteExpense(
    /** Data no formato ISO (yyyy-MM-dd). */
    val date: String? = null,
    val amount: Double? = null,
    val paymentMethod: String? = null,
    val category: String? = null,
    val place: String? = null,
    val description: String? = null,
)
