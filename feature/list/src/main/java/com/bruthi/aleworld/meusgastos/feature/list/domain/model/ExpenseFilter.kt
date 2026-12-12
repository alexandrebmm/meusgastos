package com.bruthi.aleworld.meusgastos.feature.list.domain.model

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.isReimbursementPlace

/**
 * Filtro da lista por Forma e/ou Área, e a opção "Ver ressarcimentos".
 *
 * - Forma/Área: conjunto vazio = sem filtro naquele campo. Com os dois preenchidos, o
 *   gasto precisa atender aos dois (ex.: Revolut E Lazer); dentro de um mesmo campo, basta
 *   ser um dos escolhidos (ex.: Revolut OU ActivoBank).
 * - [showReimbursements]: só os ressarcimentos ainda não efetuados (sem Valor ou sem Forma,
 *   ver [isPendingReimbursement]), cada um com o gasto imediatamente acima dele (o gasto
 *   original). Ressarcimentos já efetuados ficam de fora, junto com o gasto deles. Com
 *   Forma/Área marcadas, ficam os pares cujo gasto original atende ao filtro.
 */
data class ExpenseFilter(
    /** Nomes das Formas marcadas (as Formas são do usuário; o nome é o que as identifica). */
    val paymentMethods: Set<String> = emptySet(),
    /** Nomes das Áreas marcadas (as Áreas são do usuário; o nome é o que as identifica). */
    val categories: Set<String> = emptySet(),
    val showReimbursements: Boolean = false,
) {
    val isActive: Boolean
        get() = paymentMethods.isNotEmpty() || categories.isNotEmpty() || showReimbursements

    /**
     * Só Forma e Área. Gastos sem forma (ex.: ressarcimento pendente) ficam de fora quando
     * há filtro de Forma.
     */
    fun matches(expense: Expense): Boolean =
        (paymentMethods.isEmpty() || expense.paymentMethod?.name in paymentMethods) &&
            (categories.isEmpty() || expense.category.name in categories)

    fun toggle(paymentMethod: PaymentMethod): ExpenseFilter =
        copy(paymentMethods = paymentMethods.toggle(paymentMethod.name))

    /** true se a Forma [paymentMethod] está marcada. */
    fun isSelected(paymentMethod: PaymentMethod): Boolean = paymentMethod.name in paymentMethods

    fun toggle(category: ExpenseCategory): ExpenseFilter =
        copy(categories = categories.toggle(category.name))

    /** true se a Área [category] está marcada. */
    fun isSelected(category: ExpenseCategory): Boolean = category.name in categories

    fun toggleShowReimbursements(): ExpenseFilter = copy(showReimbursements = !showReimbursements)

    private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item
}

/**
 * Linha de ressarcimento: o Local começa com "ressarcimento" (ex.: "ressarcimento Thiago"),
 * já ressarcida ou não. Na lista ela vem sempre logo abaixo do gasto original (ver o
 * ExpenseDao), por isso o "imediatamente acima" é o gasto que a originou.
 */
val Expense.isReimbursement: Boolean
    get() = isReimbursementPlace(place)

/** Ressarcimento ainda não efetuado: falta o Valor ou a Forma. */
val Expense.isPendingReimbursement: Boolean
    get() = isReimbursement && (amount == null || paymentMethod == null)

/** Aplica [expenseFilter] à lista do mês (na ordem da tela), mantendo essa ordem. */
fun List<Expense>.applyFilter(expenseFilter: ExpenseFilter): List<Expense> {
    if (!expenseFilter.showReimbursements) return filter { expenseFilter.matches(it) }

    val keptIndexes = sortedSetOf<Int>()
    forEachIndexed { index, expense ->
        // Só os ressarcimentos pendentes; os já efetuados (com Valor e Forma) não entram.
        if (!expense.isPendingReimbursement) return@forEachIndexed
        // O gasto original é o imediatamente acima; se não houver, vale o próprio ressarcimento.
        val originalIndex = (index - 1).takeIf { it >= 0 && !this[it].isReimbursement }
        val anchor = originalIndex?.let { this[it] } ?: expense
        if (expenseFilter.matches(anchor)) {
            originalIndex?.let(keptIndexes::add)
            keptIndexes.add(index)
        }
    }
    return keptIndexes.map { this[it] }
}
