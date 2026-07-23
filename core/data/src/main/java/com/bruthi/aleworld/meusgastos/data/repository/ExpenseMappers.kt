package com.bruthi.aleworld.meusgastos.data.repository

import com.bruthi.aleworld.meusgastos.data.local.ExpenseEntity
import com.bruthi.aleworld.meusgastos.domain.model.Expense
import com.bruthi.aleworld.meusgastos.domain.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.domain.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    date = date.toEpochDay(),
    amount = amount.toPlainString(),
    paymentMethod = paymentMethod.name,
    category = category.name,
    place = place,
    description = description,
)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    date = LocalDate.ofEpochDay(date),
    amount = BigDecimal(amount),
    paymentMethod = PaymentMethod.valueOf(paymentMethod),
    category = ExpenseCategory.valueOf(category),
    place = place,
    description = description,
)

/** Linha na ordem das colunas da planilha: Data, Valor, Forma, Área, Local, Descrição. */
fun ExpenseEntity.toSheetRow(): List<String> = listOf(
    LocalDate.ofEpochDay(date).format(DateTimeFormatter.ISO_LOCAL_DATE),
    amount,
    PaymentMethod.valueOf(paymentMethod).label,
    ExpenseCategory.valueOf(category).label,
    place,
    description,
)
