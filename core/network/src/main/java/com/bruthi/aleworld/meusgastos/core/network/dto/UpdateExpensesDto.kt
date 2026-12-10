package com.bruthi.aleworld.meusgastos.core.network.dto

/**
 * Uma edição: a linha com o ID [id] (coluna H) recebe os novos valores de [row], na ordem
 * Data, Valor, Forma, Área, Local, Descrição. [month] é a aba onde ela deve estar (ex.:
 * "dezembro/2026"); se não estiver lá, o script procura nas outras abas dos meses.
 */
data class RemoteExpenseEdit(
    val id: String,
    val month: String,
    val row: List<String>,
)

/** POST que grava as edições na planilha. [token] é a senha da célula B2. */
data class UpdateExpensesRequest(
    val token: String,
    val edits: List<RemoteExpenseEdit>,
    val action: String = "updateExpenses",
)

/** Resposta de [UpdateExpensesRequest]. */
data class UpdateExpensesResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED] ou null. */
    val code: String? = null,
    val updated: Int? = null,
    /** IDs que não foram encontrados em nenhuma aba (ex.: linha apagada à mão). */
    val notFound: List<String>? = null,
)
