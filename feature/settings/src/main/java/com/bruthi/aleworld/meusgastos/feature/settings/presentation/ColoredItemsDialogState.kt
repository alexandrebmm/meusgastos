package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor
import com.bruthi.aleworld.meusgastos.core.model.parseHexColor
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText

/** Item de uma lista editável das Configurações (Área ou Forma): nome e cores ARGB. */
data class ColoredItem(
    val name: String,
    val backgroundColor: Long,
    val contentColor: Long,
)

fun ExpenseCategory.toColoredItem(): ColoredItem =
    ColoredItem(name = name, backgroundColor = backgroundColor, contentColor = contentColor)

fun PaymentMethod.toColoredItem(): ColoredItem =
    ColoredItem(name = name, backgroundColor = backgroundColor, contentColor = contentColor)

/**
 * Lista editável (ex.: "Áreas" ou "Formas"), seja no popup (com a lixeira) ou na tela
 * cheia (com o gesto de arrastar para remover).
 */
data class ColoredItemsDialogState(
    /**
     * Item arrastado na tela cheia, à espera da confirmação de remoção; null sem o popup
     * de confirmação.
     */
    val pendingRemovalName: String? = null,
    /** Item sendo removido agora (o progresso aparece na linha dele); null se nenhum. */
    val removingName: String? = null,
    /** Falha ao remover (ex.: item com gastos, sem internet); some na próxima ação. */
    val errorMessage: UiText? = null,
) {
    val isRemoving: Boolean get() = removingName != null
}

/**
 * Popup de criação (ex.: "Nova Área" ou "Nova Forma"): nome, cor de fundo (da paleta ou
 * digitada em hexadecimal), cor da letra (branca ou preta) e, nas Formas
 * ([showsReimbursementOptions]), as regras de ressarcimento.
 */
data class AddColoredItemDialogState(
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
    /** true nas Formas: mostra "Aceita ressarcimento" e "Esconde ressarcimento". */
    val showsReimbursementOptions: Boolean = false,
    /** A Forma pode receber um ressarcimento. */
    val acceptsReimbursement: Boolean = false,
    /** Com a Forma, a tela de adicionar esconde o campo "Requer ressarcimento?". */
    val hidesReimbursement: Boolean = false,
    /** true enquanto o novo item está sendo gravado na planilha. */
    val isSaving: Boolean = false,
    /** Falha ao gravar na planilha; some ao editar qualquer campo. */
    val errorMessage: UiText? = null,
) {
    /** Cor da letra em uso: a escolhida ou, sem escolha, a de maior contraste com o fundo. */
    val effectiveContentColor: Long?
        get() = backgroundColor?.let { contentColor ?: contrastingContentColor(it) }

    /** Erro do nome, mostrado logo abaixo do campo; null se não houver. */
    val nameError: UiText?
        get() {
            val trimmed = name.trim()
            return when {
                trimmed.isEmpty() -> null
                trimmed.lowercase() in existingNames -> uiText(R.string.colored_item_name_exists)
                else -> null
            }
        }

    /** Erro do código do fundo; só aparece depois que algo foi digitado. */
    val hexError: UiText?
        get() = if (hexText.isNotBlank() && parseHexColor(hexText) == null) {
            uiText(R.string.colored_item_hex_format)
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

/** Cores de letra que o usuário pode escolher: branca e preta (ARGB). */
const val WHITE_CONTENT_COLOR: Long = 0xFFFFFFFF
const val BLACK_CONTENT_COLOR: Long = 0xFF000000
