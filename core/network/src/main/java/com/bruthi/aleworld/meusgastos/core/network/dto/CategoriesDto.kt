package com.bruthi.aleworld.meusgastos.core.network.dto

/** Código devolvido ao tentar remover Áreas que ainda aparecem em gastos da planilha. */
const val ERROR_CODE_CATEGORY_IN_USE = "CATEGORY_IN_USE"

/**
 * Uma Área da aba Configurações: nome (coluna C) e cor de fundo (coluna D), em "#rrggbb".
 * [fontColor] é calculada pelo script a partir do fundo; ao enviar, é ignorada.
 */
data class RemoteCategory(
    val name: String?,
    val background: String?,
    val fontColor: String?,
)

/** POST que lê as Áreas da coluna C. [token] é a senha da célula B2. */
data class GetCategoriesRequest(
    val token: String,
    val action: String = "getCategories",
)

/**
 * POST que substitui a lista inteira de Áreas nas colunas C/D (adicionar ou remover é
 * sempre mandar a lista nova). [token] é a senha da célula B2.
 */
data class SetCategoriesRequest(
    val token: String,
    val categories: List<RemoteCategory>,
    val action: String = "setCategories",
)

/** Resposta das ações de Áreas. [categories] é a lista que ficou gravada na planilha. */
data class CategoriesResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED], [ERROR_CODE_CATEGORY_IN_USE] ou null. */
    val code: String? = null,
    val categories: List<RemoteCategory>? = null,
    /** Com [ERROR_CODE_CATEGORY_IN_USE]: as Áreas que ainda aparecem em gastos da planilha. */
    val inUse: List<String>? = null,
)
