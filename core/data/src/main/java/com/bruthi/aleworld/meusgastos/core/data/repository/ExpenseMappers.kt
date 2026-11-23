package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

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

/**
 * Linha na ordem das colunas da planilha: Data, Valor, Forma, Área, Local, Descrição.
 * Data e valor seguem o padrão pt-BR: mês abreviado em português do Brasil e vírgula decimal
 * ("12,34"), que a planilha com localidade Brasil entende como número. Na base local o
 * valor continua guardado com ponto (formato do BigDecimal).
 */
fun ExpenseEntity.toSheetRow(): List<String> = listOf(
    LocalDate.ofEpochDay(date).format(DateTimeFormatter.ofPattern("dd/MMM/yyyy", Locale("pt", "BR"))),
    amount.replace('.', ','),
    PaymentMethod.valueOf(paymentMethod).label,
    ExpenseCategory.valueOf(category).label,
    place,
    description,
)
