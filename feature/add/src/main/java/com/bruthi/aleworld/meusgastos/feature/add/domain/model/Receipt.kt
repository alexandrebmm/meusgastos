package com.bruthi.aleworld.meusgastos.feature.add.domain.model

import java.math.BigDecimal
import java.text.Normalizer
import java.time.DateTimeException
import java.time.LocalDate

/** O que foi lido na foto de um recibo; null no que não foi encontrado. */
data class ReceiptData(
    val total: BigDecimal? = null,
    val date: LocalDate? = null,
    val store: String? = null,
) {
    /** Nada foi encontrado. */
    val isEmpty: Boolean get() = total == null && date == null && store == null
}

/**
 * Interpreta o texto de um recibo português, já em linhas da foto (de cima para baixo, cada
 * linha da esquerda para a direita):
 * - total: o valor de uma linha com "TOTAL" ou "A PAGAR" (ex.: "TOTAL A PAGAR 12,50 €"),
 *   fora subtotal, IVA, troco e valor entregue. Se o valor estiver na linha de baixo,
 *   também vale. Sem nenhuma dessas linhas, o maior valor do recibo;
 * - data: a primeira data válida que não seja depois de [today] (dd/mm/aaaa, dd-mm-aaaa,
 *   dd.mm.aa ou aaaa-mm-dd);
 * - loja: a primeira linha do topo que pareça um nome (com letras, sem "FATURA", NIF,
 *   morada, telefone, data ou valor), do jeito que foi lida.
 */
fun parseReceipt(rows: List<String>, today: LocalDate): ReceiptData {
    val cleanRows = rows.map { it.replace(Regex("\\s+"), " ").trim() }.filter { it.isNotEmpty() }
    return ReceiptData(
        total = findTotal(cleanRows),
        date = findDate(cleanRows, today),
        store = findStore(cleanRows),
    )
}

// region Total

/** "12,50", "12.50", "1.234,56" e "1 234,56"; não pega percentagens ("23,00%"). */
private val AmountRegex = Regex("""(?<![\d.,])(\d{1,3}(?:[ .]\d{3})+|\d+)[,.](\d{2})(?![\d%]|\s?%)""")

private val TotalKeywords = listOf("TOTAL", "A PAGAR")

/** Linhas com "TOTAL" que não são o total pago. */
private val NotTotalKeywords = listOf(
    "SUBTOTAL", "SUB-TOTAL", "SUB TOTAL", "TOTAL IVA", "TOTAL DO IVA", "IVA TOTAL", "S/IVA", "S/ IVA",
    "SEM IVA", "ILIQUIDO", "DESCONTO", "POUPANCA", "TROCO",
)

/** Linhas que nunca têm o total (troco, valor entregue, impostos, dados da empresa). */
private val NeverTotalWords = wordsRegex(
    "TROCO", "DINHEIRO", "NUMERARIO", "ENTREGUE", "RECEBIDO", "NIF", "CONTRIBUINTE", "CAPITAL",
    "TEL", "TELEF", "IVA", "DESCONTO", "POUPANCA",
)

private const val MAX_TOTAL = 100_000

private fun findTotal(rows: List<String>): BigDecimal? {
    val normalized = rows.map(::normalize)
    val candidates = mutableListOf<Pair<Boolean, BigDecimal>>()
    normalized.forEachIndexed { index, row ->
        if (TotalKeywords.none { it in row } || NotTotalKeywords.any { it in row }) return@forEachIndexed
        // O valor pode estar na mesma linha ou, numa foto torta, na linha de baixo.
        val amount = amountsOf(rows[index]).lastOrNull()
            ?: rows.getOrNull(index + 1)?.takeIf { !hasLetters(it) }?.let { amountsOf(it).lastOrNull() }
            ?: return@forEachIndexed
        candidates += ("A PAGAR" in row) to amount
    }
    val fromTotalRows = candidates.filter { it.first }.maxOfOrNull { it.second }
        ?: candidates.maxOfOrNull { it.second }
    val total = fromTotalRows
        ?: rows.indices
            .filter { index -> !NeverTotalWords.containsMatchIn(normalized[index]) }
            .flatMap { amountsOf(rows[it]) }
            .maxOrNull()
    return total?.takeIf { it > BigDecimal.ZERO && it < BigDecimal(MAX_TOTAL) }
}

/** Valores da linha, sem contar as datas (ex.: "03.12.2026" não vira 3,12). */
private fun amountsOf(row: String): List<BigDecimal> {
    val withoutDates = DateRegexes.fold(row) { text, regex -> regex.replace(text, " ") }
    return AmountRegex.findAll(withoutDates).mapNotNull { match ->
        val integer = match.groupValues[1].replace(" ", "").replace(".", "")
        "$integer.${match.groupValues[2]}".toBigDecimalOrNull()
    }.toList()
}

// endregion

// region Data

private val DayFirstDate = Regex("""(?<!\d)(\d{1,2})[/.-](\d{1,2})[/.-](\d{4}|\d{2})(?!\d)""")
private val YearFirstDate = Regex("""(?<!\d)(\d{4})[/.-](\d{1,2})[/.-](\d{1,2})(?!\d)""")
private val DateRegexes = listOf(YearFirstDate, DayFirstDate)

private fun findDate(rows: List<String>, today: LocalDate): LocalDate? =
    rows.asSequence().flatMap(::datesOf).firstOrNull { !it.isAfter(today) }

private fun datesOf(row: String): Sequence<LocalDate> =
    YearFirstDate.findAll(row).mapNotNull { m ->
        dateOrNull(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())
    } + DayFirstDate.findAll(row).mapNotNull { m ->
        val year = m.groupValues[3].toInt().let { if (it < 100) 2000 + it else it }
        dateOrNull(year, m.groupValues[2].toInt(), m.groupValues[1].toInt())
    }

private fun dateOrNull(year: Int, month: Int, day: Int): LocalDate? =
    try {
        LocalDate.of(year, month, day).takeIf { year >= MIN_RECEIPT_YEAR }
    } catch (e: DateTimeException) {
        null
    }

private const val MIN_RECEIPT_YEAR = 2000

// endregion

// region Loja

/** Palavras de linhas do topo que não são o nome da loja (cabeçalho, morada, contatos). */
private val NotStoreWords = wordsRegex(
    "FATURA", "FACTURA", "RECIBO", "TALAO", "ORIGINAL", "DUPLICADO", "NIF", "N\\.I\\.F", "CONTRIBUINTE",
    "CLIENTE", "CONSUMIDOR", "DATA", "HORA", "RUA", "R\\.", "AV\\.?", "AVENIDA", "LARGO", "PRACA",
    "ESTRADA", "TEL", "TELEF", "TLF", "TLM", "FAX", "WWW", "HTTPS?", "CAPITAL", "CONSERVATORIA",
    "BEM-VINDO", "BEM VINDO", "OBRIGADO", "CAIXA", "OPERADOR", "DOC", "COPIA", "IVA",
)

private val PostalCode = Regex("""\d{4}-\d{3}""")

private const val STORE_SEARCH_ROWS = 8
private const val MIN_STORE_LETTERS = 3
private const val MAX_STORE_LENGTH = 60

private fun findStore(rows: List<String>): String? =
    rows.take(STORE_SEARCH_ROWS).firstOrNull { row ->
        val normalized = normalize(row)
        val letters = row.count { it.isLetter() }
        val digits = row.count { it.isDigit() }
        letters >= MIN_STORE_LETTERS &&
            digits * 3 <= letters &&
            !NotStoreWords.containsMatchIn(normalized) &&
            '@' !in row &&
            !PostalCode.containsMatchIn(row) &&
            DateRegexes.none { it.containsMatchIn(row) } &&
            amountsOf(row).isEmpty()
    }?.trim(' ', '*', '-', ',', ':')?.take(MAX_STORE_LENGTH)?.takeIf { it.isNotBlank() }

// endregion

/** Alguma das [words] (expressões regulares) como palavra inteira. */
private fun wordsRegex(vararg words: String): Regex =
    Regex(words.joinToString("|", prefix = "(?<![A-Z])(?:", postfix = ")(?![A-Z])"))

private fun hasLetters(text: String): Boolean = text.any { it.isLetter() }

/** Maiúsculas e sem acentos, para comparar com as palavras-chave. */
private fun normalize(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .uppercase()
