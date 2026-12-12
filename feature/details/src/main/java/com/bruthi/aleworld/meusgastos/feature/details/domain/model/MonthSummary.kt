package com.bruthi.aleworld.meusgastos.feature.details.domain.model

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.unknownPaymentMethod
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

/** Quanto uma Área somou no mês, e no mês anterior. */
data class CategoryShare(
    val category: ExpenseCategory,
    val total: BigDecimal,
    /** % do total do mês (sem casas); null se o total do mês for zero. */
    val shareOfMonth: BigDecimal?,
    /** Total no mês anterior (zero se não houve gasto nela); null sem o mês anterior no celular. */
    val previousTotal: BigDecimal?,
) {
    /** Variação em relação ao mês anterior, em % (ver [percentChange]). */
    val changePercent: BigDecimal? get() = previousTotal?.let { percentChange(it, total) }
}

/** Quanto uma Forma somou no mês. */
data class PaymentMethodShare(
    val paymentMethod: PaymentMethod,
    val total: BigDecimal,
    val shareOfMonth: BigDecimal?,
)

/**
 * Resumo de um mês para a tela "Resumo do mês": total, total do mês anterior e os totais
 * por Área e por Forma, do maior para o menor. As somas seguem a "Listar": um
 * ressarcimento ligado a um gasto conta no mês (e na Área) do gasto original, e linhas sem
 * valor não somam nada.
 */
data class MonthSummary(
    val month: YearMonth,
    val total: BigDecimal,
    /** Total do mês anterior; null se ele não estiver no celular nem tiver o total da planilha. */
    val previousTotal: BigDecimal?,
    /** true se os gastos do mês anterior estão no celular (dá para comparar cada Área). */
    val hasPreviousDetails: Boolean,
    val byCategory: List<CategoryShare>,
    val byPaymentMethod: List<PaymentMethodShare>,
    /** Quantos gastos com valor entraram nas somas. */
    val expenseCount: Int,
) {
    val previousMonth: YearMonth get() = month.minusMonths(1)

    /** Variação do total em relação ao mês anterior, em %. */
    val totalChangePercent: BigDecimal? get() = previousTotal?.let { percentChange(it, total) }
}

/**
 * Monta o [MonthSummary] de [month] a partir dos gastos dele ([expenses]) e dos do mês
 * anterior ([previousExpenses], null se não estiverem no celular). Sem os gastos do mês
 * anterior, [previousSheetTotal] (o total da aba da planilha, se conhecido) ainda permite
 * comparar o total.
 *
 * Na lista por Área, entram também as Áreas que só tiveram gasto no mês anterior (com
 * total zero), para mostrar a queda.
 */
fun buildMonthSummary(
    month: YearMonth,
    expenses: List<Expense>,
    previousExpenses: List<Expense>?,
    previousSheetTotal: BigDecimal? = null,
): MonthSummary {
    val withAmount = expenses.filter { it.amount != null }
    val total = withAmount.sumOfAmounts()
    val previousWithAmount = previousExpenses?.filter { it.amount != null }
    val previousTotal = previousWithAmount?.sumOfAmounts() ?: previousSheetTotal

    val currentByCategory = withAmount.groupBy { it.category.name.lowercase() }
    val previousByCategory = previousWithAmount.orEmpty().groupBy { it.category.name.lowercase() }
    val categoryKeys = currentByCategory.keys + previousByCategory.keys
    val byCategory = categoryKeys
        .map { key ->
            val current = currentByCategory[key].orEmpty()
            val previous = previousByCategory[key].orEmpty()
            val categoryTotal = current.sumOfAmounts()
            CategoryShare(
                category = (current.firstOrNull() ?: previous.first()).category,
                total = categoryTotal,
                shareOfMonth = percentOf(categoryTotal, total),
                previousTotal = if (previousWithAmount != null) previous.sumOfAmounts() else null,
            )
        }
        .sortedWith(
            compareByDescending<CategoryShare> { it.total }
                .thenByDescending { it.previousTotal ?: BigDecimal.ZERO },
        )

    val byPaymentMethod = withAmount
        .groupBy { it.paymentMethod?.name?.lowercase().orEmpty() }
        .map { (_, group) ->
            val methodTotal = group.sumOfAmounts()
            PaymentMethodShare(
                paymentMethod = group.first().paymentMethod ?: unknownPaymentMethod(NO_PAYMENT_METHOD),
                total = methodTotal,
                shareOfMonth = percentOf(methodTotal, total),
            )
        }
        .sortedByDescending { it.total }

    return MonthSummary(
        month = month,
        total = total,
        previousTotal = previousTotal,
        hasPreviousDetails = previousWithAmount != null,
        byCategory = byCategory,
        byPaymentMethod = byPaymentMethod,
        expenseCount = withAmount.size,
    )
}

/** Nome (vazio) da Forma dos gastos sem Forma; a tela mostra "Sem forma". */
const val NO_PAYMENT_METHOD = ""

/**
 * (atual − anterior) ÷ anterior, em %, sem casas. Null se [previous] for zero ou negativo
 * (não há base para a porcentagem: o gasto é novo neste mês).
 */
fun percentChange(previous: BigDecimal, current: BigDecimal): BigDecimal? =
    if (previous.signum() <= 0) {
        null
    } else {
        current.subtract(previous).multiply(HUNDRED).divide(previous, 0, RoundingMode.HALF_UP)
    }

/** [part] em % de [whole], sem casas; null se [whole] for zero ou negativo. */
fun percentOf(part: BigDecimal, whole: BigDecimal): BigDecimal? =
    if (whole.signum() <= 0) null else part.multiply(HUNDRED).divide(whole, 0, RoundingMode.HALF_UP)

private val HUNDRED = BigDecimal(100)

private fun List<Expense>.sumOfAmounts(): BigDecimal =
    mapNotNull { it.amount }.fold(BigDecimal.ZERO, BigDecimal::add)
