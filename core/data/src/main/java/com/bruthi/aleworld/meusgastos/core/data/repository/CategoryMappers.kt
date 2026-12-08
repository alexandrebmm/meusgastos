package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.CategoryEntity
import com.bruthi.aleworld.meusgastos.core.model.DEFAULT_CATEGORY_BACKGROUND
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor
import com.bruthi.aleworld.meusgastos.core.model.parseHexColor
import com.bruthi.aleworld.meusgastos.core.model.toHexColor
import com.bruthi.aleworld.meusgastos.core.network.dto.RemoteCategory

fun CategoryEntity.toDomain(): ExpenseCategory = ExpenseCategory(
    name = name,
    backgroundColor = backgroundColor,
    contentColor = contentColor,
)

fun ExpenseCategory.toEntity(position: Int): CategoryEntity = CategoryEntity(
    name = name,
    backgroundColor = backgroundColor,
    contentColor = contentColor,
    position = position,
)

fun ExpenseCategory.toRemote(): RemoteCategory = RemoteCategory(
    name = name,
    background = backgroundColor.toHexColor(),
    fontColor = contentColor.toHexColor(),
)

/**
 * Áreas vindas da planilha, na ordem dela, prontas para o Room. Nomes vazios e repetidos
 * (sem diferenciar maiúsculas) são ignorados; cor inválida ou ausente vira o fundo
 * padrão e a letra de maior contraste.
 */
fun List<RemoteCategory>.toCategoryEntities(): List<CategoryEntity> {
    val seen = mutableSetOf<String>()
    return mapNotNull { remote ->
        val name = remote.name?.trim().orEmpty()
        if (name.isEmpty() || !seen.add(name.lowercase())) return@mapNotNull null
        val background = parseHexColor(remote.background) ?: DEFAULT_CATEGORY_BACKGROUND
        ExpenseCategory(
            name = name,
            backgroundColor = background,
            contentColor = parseHexColor(remote.fontColor) ?: contrastingContentColor(background),
        )
    }.mapIndexed { position, category -> category.toEntity(position) }
}
