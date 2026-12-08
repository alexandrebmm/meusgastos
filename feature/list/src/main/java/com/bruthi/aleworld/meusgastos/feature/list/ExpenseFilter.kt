package com.bruthi.aleworld.meusgastos.feature.list

import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod

/**
 * Filtro da lista por Forma e/ou Área. Conjunto vazio = sem filtro naquele campo. Com os
 * dois preenchidos, o gasto precisa atender aos dois (ex.: Revolut E Lazer); dentro de
 * um mesmo campo, basta ser um dos escolhidos (ex.: Revolut OU ActivoBank).
 */
data class ExpenseFilter(
    val paymentMethods: Set<PaymentMethod> = emptySet(),
    val categories: Set<ExpenseCategory> = emptySet(),
) {
    val isActive: Boolean get() = paymentMethods.isNotEmpty() || categories.isNotEmpty()

    /** Gastos sem forma (ex.: ressarcimento) ficam de fora quando há filtro de Forma. */
    fun matches(expense: Expense): Boolean =
        (paymentMethods.isEmpty() || expense.paymentMethod in paymentMethods) &&
            (categories.isEmpty() || expense.category in categories)

    fun toggle(paymentMethod: PaymentMethod): ExpenseFilter =
        copy(paymentMethods = paymentMethods.toggle(paymentMethod))

    fun toggle(category: ExpenseCategory): ExpenseFilter =
        copy(categories = categories.toggle(category))

    private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item
}
