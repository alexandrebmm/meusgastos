package com.bruthi.aleworld.meusgastos.core.ui.text

import android.content.Context
import androidx.annotation.ArrayRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.bruthi.aleworld.meusgastos.core.ui.R

/**
 * Texto a exibir, resolvido só na tela (onde há um [Context]): permite que ViewModels e
 * funções de formatação montem mensagens sem conhecer os recursos de texto. Argumentos que
 * também são [UiText] são resolvidos antes de entrar no texto.
 */
sealed interface UiText {

    /** Texto pronto, que não vem dos recursos (ex.: um nome digitado pelo usuário). */
    data class Raw(val value: String) : UiText

    /** `<string>` [id], formatado com [args]. */
    data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

    /** `<plurals>` [id] para [count], formatado com [args] (por padrão, o próprio [count]). */
    data class Plural(
        @PluralsRes val id: Int,
        val count: Int,
        val args: List<Any> = listOf(count),
    ) : UiText

    /** Item [index] do `<string-array>` [id]. */
    data class ArrayItem(@ArrayRes val id: Int, val index: Int) : UiText

    /** [parts] resolvidas e unidas por [separator]. */
    data class Joined(val parts: List<UiText>, val separator: String = " ") : UiText
}

/** Atalho para [UiText.Resource]. */
fun uiText(@StringRes id: Int, vararg args: Any): UiText = UiText.Resource(id, args.toList())

/** Atalho para [UiText.Plural] (sem [args], o próprio [count] é o argumento). */
fun pluralText(@PluralsRes id: Int, count: Int, vararg args: Any): UiText =
    UiText.Plural(id, count, if (args.isEmpty()) listOf(count) else args.toList())

/** Atalho para [UiText.Raw]. */
fun String.toUiText(): UiText = UiText.Raw(this)

/** O texto, com os recursos de [context]. */
fun UiText.asString(context: Context): String = when (this) {
    is UiText.Raw -> value
    is UiText.Resource -> context.getString(id, *args.resolve(context))
    is UiText.Plural -> context.resources.getQuantityString(id, count, *args.resolve(context))
    is UiText.ArrayItem -> context.resources.getStringArray(id)[index]
    is UiText.Joined -> parts.joinToString(separator) { it.asString(context) }
}

/** O texto, na tela. */
@Composable
fun UiText.asString(): String = asString(LocalContext.current)

private fun List<Any>.resolve(context: Context): Array<Any> =
    map { if (it is UiText) it.asString(context) else it }.toTypedArray()

/** "a", "a e b", "a, b e c" (com os textos de `list_separator` e `list_and`). */
fun List<UiText>.joinWithAnd(): UiText = when (size) {
    0 -> UiText.Raw("")
    1 -> first()
    else -> uiText(
        R.string.list_and,
        UiText.Joined(dropLast(1), separator = ", "),
        last(),
    )
}
