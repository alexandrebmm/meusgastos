package com.bruthi.aleworld.meusgastos.core.model

/**
 * Área de um gasto. As Áreas são do usuário: ele as adiciona e remove na tela de
 * Configurações, e elas ficam na aba Configurações da planilha (coluna C, que manda na
 * lista) e na tabela `categories` do celular.
 *
 * [name] é o texto exibido no app e gravado na coluna Área da planilha; também é o que o
 * banco local guarda em cada gasto. As cores são ARGB (0xFFRRGGBB): [backgroundColor] é o
 * fundo (coluna D da aba Configurações) e [contentColor] a cor da letra (coluna E, branca
 * ou preta), as mesmas da formatação da planilha.
 */
data class ExpenseCategory(
    val name: String,
    val backgroundColor: Long,
    val contentColor: Long,
) {
    /** Texto exibido: o próprio nome. */
    val label: String get() = name
}

/** Fundo das Áreas sem cor definida (ex.: digitadas à mão na planilha sem cor). */
const val DEFAULT_CATEGORY_BACKGROUND: Long = 0xFFB7B7B7

/** true se [name] pode ser o nome de uma Área: não vazio (cada Área ocupa uma célula). */
fun isValidCategoryName(name: String): Boolean = name.isNotBlank()

/**
 * Área que não está na lista (ex.: um gasto antigo cuja Área foi escrita à mão na
 * planilha): fundo cinza e a letra que mais contrasta.
 */
fun unknownCategory(name: String): ExpenseCategory = ExpenseCategory(
    name = name,
    backgroundColor = DEFAULT_CATEGORY_BACKGROUND,
    contentColor = contrastingContentColor(DEFAULT_CATEGORY_BACKGROUND),
)

/** "#rrggbb" ou "rrggbb" (maiúsculas ou não) -> ARGB opaco; qualquer outra coisa -> null. */
fun parseHexColor(hex: String?): Long? {
    val digits = hex?.trim()?.removePrefix("#") ?: return null
    if (digits.length != 6) return null
    return digits.toLongOrNull(16)?.let { 0xFF000000 or it }
}

/** ARGB -> "#rrggbb" (minúsculas, sem o alfa), o formato gravado na planilha. */
fun Long.toHexColor(): String = "#" + (this and 0xFFFFFF).toString(16).padStart(6, '0')

/**
 * Branco ou preto para a letra sobre [background], pelo brilho percebido (fórmula YIQ):
 * fundos claros (brilho >= [LIGHT_BACKGROUND_BRIGHTNESS]) ficam com letra preta. É a
 * sugestão inicial ao criar uma Área e a mesma regra do Apps Script (`contrastingFontColor`)
 * para Áreas sem cor da letra na planilha.
 */
fun contrastingContentColor(background: Long): Long {
    val red = (background shr 16) and 0xFF
    val green = (background shr 8) and 0xFF
    val blue = background and 0xFF
    val brightness = (red * 299 + green * 587 + blue * 114) / 1000.0
    return if (brightness >= LIGHT_BACKGROUND_BRIGHTNESS) BLACK else WHITE
}

/** Brilho (0 a 255) a partir do qual o fundo é considerado claro. */
private const val LIGHT_BACKGROUND_BRIGHTNESS = 150.0

private const val WHITE: Long = 0xFFFFFFFF
private const val BLACK: Long = 0xFF000000
