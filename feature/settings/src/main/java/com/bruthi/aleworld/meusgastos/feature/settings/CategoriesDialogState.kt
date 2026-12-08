package com.bruthi.aleworld.meusgastos.feature.settings

import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor

/** Popup "Áreas": a lista de Áreas, cada uma com o botão de remover. */
data class CategoriesDialogState(
    /** Área sendo removida agora (o progresso aparece na linha dela); null se nenhuma. */
    val removingName: String? = null,
    /** Falha ao remover (ex.: Área com gastos, sem internet); some na próxima ação. */
    val errorMessage: String? = null,
) {
    val isRemoving: Boolean get() = removingName != null
}

/**
 * Popup "Nova Área": nome e cor de fundo. A cor da letra é escolhida sozinha (branco ou
 * preto, o que contrastar mais com o fundo).
 */
data class AddCategoryDialogState(
    val name: String = "",
    /** Fundo escolhido na paleta (ARGB); null até o usuário escolher. */
    val backgroundColor: Long? = null,
    /** Nomes já usados, em minúsculas, para avisar de nome repetido enquanto digita. */
    val existingNames: Set<String> = emptySet(),
    /** true enquanto a nova Área está sendo gravada na planilha. */
    val isSaving: Boolean = false,
    /** Falha ao gravar na planilha; some ao editar o nome ou a cor. */
    val errorMessage: String? = null,
) {
    /** Cor da letra para o fundo escolhido. */
    val contentColor: Long? get() = backgroundColor?.let(::contrastingContentColor)

    /** Erro do nome, mostrado logo abaixo do campo; null se não houver. */
    val nameError: String?
        get() {
            val trimmed = name.trim()
            return when {
                trimmed.isEmpty() -> null
                trimmed.lowercase() in existingNames -> "Já existe uma Área com esse nome."
                else -> null
            }
        }

    /** "Adicionar" só fica ativo com nome válido, cor escolhida e nada sendo gravado. */
    val canConfirm: Boolean
        get() = name.isNotBlank() && nameError == null && backgroundColor != null && !isSaving
}
