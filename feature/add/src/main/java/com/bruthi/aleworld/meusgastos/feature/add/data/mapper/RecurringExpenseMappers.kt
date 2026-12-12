package com.bruthi.aleworld.meusgastos.feature.add.data.mapper

import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseEntity
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.unknownCategory
import com.bruthi.aleworld.meusgastos.core.model.unknownPaymentMethod
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringMode
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.dueDate
import java.time.YearMonth

/**
 * Entidade → domínio. Área e Forma são procuradas pelo nome (sem diferenciar maiúsculas) nas
 * listas atuais, para virem com as cores certas; se não existirem mais, ficam cinza.
 */
fun RecurringExpenseEntity.toDomain(
    categoriesByName: Map<String, ExpenseCategory>,
    paymentMethodsByName: Map<String, PaymentMethod>,
): RecurringExpense = RecurringExpense(
    id = id,
    dayOfMonth = dayOfMonth,
    amount = amount?.toBigDecimalOrNull(),
    paymentMethod = paymentMethodsByName[paymentMethod.lowercase()] ?: unknownPaymentMethod(paymentMethod),
    category = categoriesByName[category.lowercase()] ?: unknownCategory(category),
    place = place,
    description = description,
    mode = RecurringMode.entries.firstOrNull { it.name == mode } ?: RecurringMode.REMIND,
    lastHandledMonth = lastHandledMonth?.let { runCatching { YearMonth.parse(it) }.getOrNull() },
)

fun RecurringExpense.toEntity(): RecurringExpenseEntity = RecurringExpenseEntity(
    id = id,
    dayOfMonth = dayOfMonth,
    amount = amount?.toPlainString(),
    paymentMethod = paymentMethod.name,
    category = category.name,
    place = place.trim(),
    description = description.trim(),
    mode = mode.name,
    lastHandledMonth = lastHandledMonth?.toString(),
)

/** O gasto que um recorrente gera em [month], na data dele. */
fun RecurringExpense.toExpense(month: YearMonth): Expense = Expense(
    date = dueDate(month),
    amount = amount,
    paymentMethod = paymentMethod,
    category = category,
    place = place,
    description = description,
    requiresReimbursement = false,
    reimbursementPerson = null,
)
