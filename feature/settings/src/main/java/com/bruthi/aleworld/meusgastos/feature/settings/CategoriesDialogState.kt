package com.bruthi.aleworld.meusgastos.feature.settings

import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor
import com.bruthi.aleworld.meusgastos.core.model.parseHexColor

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
 * Popup "Nova Área": nome, cor de fundo (da paleta ou digitada em hexadecimal) e cor da
 * letra (branca ou preta).
 */
data class AddCategoryDialogState(
    val name: String = "",
    /** Fundo escolhido (ARGB); null até o usuário escolher ou digitar um código válido. */
    val backgroundColor: Long? = null,
    /** Campo "Código do fundo" ("#rrggbb"); acompanha a cor escolhida na paleta. */
    val hexText: String = "",
    /**
     * Cor da letra escolhida pelo usuário (branco ou preto, ARGB); null enquanto ele não
     * escolher, e aí vale a que mais contrasta com o fundo.
     */
    val contentColor: Long? = null,
    /** Nomes já usados, em minúsculas, para avisar de nome repetido enquanto digita. */
    val existingNames: Set<String> = emptySet(),
    /** true enquanto a nova Área está sendo gravada na planilha. */
    val isSaving: Boolean = false,
    /** Falha ao gravar na planilha; some ao editar o nome ou as cores. */
    val errorMessage: String? = null,
) {
    /** Cor da letra em uso: a escolhida ou, sem escolha, a de maior contraste com o fundo. */
    val effectiveContentColor: Long?
        get() = backgroundColor?.let { contentColor ?: contrastingContentColor(it) }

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

    /** Erro do código do fundo; só aparece depois que algo foi digitado. */
    val hexError: String?
        get() = if (hexText.isNotBlank() && parseHexColor(hexText) == null) {
            "Use o formato #rrggbb (ex.: #3d85c6)."
        } else {
            null
        }

    /** "Adicionar" só fica ativo com nome e fundo válidos e nada sendo gravado. */
    val canConfirm: Boolean
        get() = name.isNotBlank() &&
            nameError == null &&
            hexError == null &&
            backgroundColor != null &&
            !isSaving
}

/** Cores de letra que o usuário pode escolher para uma Área: branca e preta (ARGB). */
const val CATEGORY_WHITE_CONTENT: Long = 0xFFFFFFFF
const val CATEGORY_BLACK_CONTENT: Long = 0xFF000000
