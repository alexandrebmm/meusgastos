package com.bruthi.aleworld.meusgastos.feature.settings

import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Resolve um [UiText] nos testes de unidade (sem Android), lendo os textos do
 * `strings.xml` do `:core:ui`. Assim os testes conferem o texto que o usuário vê.
 */
fun UiText.resolveForTest(): String = when (this) {
    is UiText.Raw -> value
    is UiText.Resource -> TestStrings.format(TestStrings.string(id), args)
    is UiText.Plural -> TestStrings.format(TestStrings.plural(id, count), args)
    is UiText.ArrayItem -> TestStrings.array(id)[index]
    is UiText.Joined -> parts.joinToString(separator) { it.resolveForTest() }
}

private object TestStrings {
    private val PtBr = Locale("pt", "BR")

    private val document: Element by lazy {
        val file = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "core/ui/src/main/res/values/strings.xml") }
            .first { it.exists() }
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
    }

    fun string(id: Int): String = element("string", nameOf(R.string::class.java, id)).textContent.unescape()

    /** Em pt-BR, "one" vale para 0 e 1. */
    fun plural(id: Int, count: Int): String {
        val quantity = if (count == 0 || count == 1) "one" else "other"
        val items = element("plurals", nameOf(R.plurals::class.java, id)).getElementsByTagName("item")
        return (0 until items.length).map { items.item(it) as Element }
            .first { it.getAttribute("quantity") == quantity }
            .textContent.unescape()
    }

    fun array(id: Int): List<String> {
        val items = element("string-array", nameOf(R.array::class.java, id)).getElementsByTagName("item")
        return (0 until items.length).map { items.item(it).textContent.unescape() }
    }

    fun format(pattern: String, args: List<Any>): String {
        val resolved = args.map { if (it is UiText) it.resolveForTest() else it }.toTypedArray()
        return if (resolved.isEmpty() && !pattern.contains("%%")) pattern else String.format(PtBr, pattern, *resolved)
    }

    private fun element(tag: String, name: String): Element {
        val nodes = document.getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }.first { it.getAttribute("name") == name }
    }

    private fun nameOf(type: Class<*>, id: Int): String =
        type.fields.first { it.getInt(null) == id }.name

    /** Tira as aspas de fora (textos com espaço nas pontas) e desfaz os escapes do XML. */
    private fun String.unescape(): String =
        (if (length >= 2 && startsWith("\"") && endsWith("\"") && !endsWith("\\\"")) substring(1, length - 1) else this)
            .replace("\\n", "\n").replace("\\'", "'").replace("\\\"", "\"").replace("\\@", "@").replace("\\?", "?")
}
