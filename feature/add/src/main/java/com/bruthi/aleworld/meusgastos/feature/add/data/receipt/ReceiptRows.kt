package com.bruthi.aleworld.meusgastos.feature.add.data.receipt

/** Uma linha de texto reconhecida na foto e a posição dela (em pixels). */
data class RecognizedLine(
    val text: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val centerY: Float get() = (top + bottom) / 2f
    val height: Int get() = bottom - top
}

/**
 * Junta as linhas que estão na mesma altura da foto numa só (da esquerda para a direita) e
 * devolve as linhas de cima para baixo. O leitor costuma separar as colunas do recibo
 * ("TOTAL" de um lado e "12,50 €" do outro); juntas, o total e o valor ficam na mesma linha.
 */
fun groupIntoRows(lines: List<RecognizedLine>): List<String> {
    val rows = mutableListOf<MutableList<RecognizedLine>>()
    lines.filter { it.text.isNotBlank() }.sortedBy { it.centerY }.forEach { line ->
        val current = rows.lastOrNull()
        val sameRow = current != null &&
            kotlin.math.abs(line.centerY - current.map { it.centerY }.average()) <=
            current.minOf { it.height }.coerceAtLeast(1) * SAME_ROW_TOLERANCE
        if (sameRow) current!!.add(line) else rows.add(mutableListOf(line))
    }
    return rows.map { row -> row.sortedBy { it.left }.joinToString(" ") { it.text.trim() } }
}

/** Quanto o centro de uma linha pode se afastar do da outra (em alturas de linha). */
private const val SAME_ROW_TOLERANCE = 0.5
