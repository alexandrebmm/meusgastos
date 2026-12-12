package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.annotation.StringRes
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.core.ui.text.uiText

/** Qual lista editável das Configurações: Áreas ou Formas. Decide os textos da tela. */
enum class ColoredListKind(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val addLabelRes: Int,
    @StringRes val removeTitleRes: Int,
    @StringRes val removeMessageRes: Int,
    @StringRes private val inUseRes: Int,
    @StringRes private val inUseManyRes: Int,
) {
    CATEGORIES(
        titleRes = R.string.categories_title,
        descriptionRes = R.string.categories_description,
        addLabelRes = R.string.categories_add,
        removeTitleRes = R.string.categories_remove_title,
        removeMessageRes = R.string.categories_remove_message,
        inUseRes = R.string.categories_in_use,
        inUseManyRes = R.string.categories_in_use_many,
    ),
    PAYMENT_METHODS(
        titleRes = R.string.payment_methods_title,
        descriptionRes = R.string.payment_methods_description,
        addLabelRes = R.string.payment_methods_add,
        removeTitleRes = R.string.payment_methods_remove_title,
        removeMessageRes = R.string.payment_methods_remove_message,
        inUseRes = R.string.payment_methods_in_use,
        inUseManyRes = R.string.payment_methods_in_use_many,
    ),
    ;

    /** "Não dá para remover: há gastos com a Área Lazer." (ou "com as Áreas A, B."). */
    fun inUseMessage(names: List<String>): UiText =
        if (names.size == 1) {
            uiText(inUseRes, names.single())
        } else {
            uiText(inUseManyRes, names.joinToString(", "))
        }
}
