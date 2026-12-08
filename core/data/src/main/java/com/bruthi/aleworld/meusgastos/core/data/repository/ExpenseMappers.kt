package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.unknownCategory
import com.bruthi.aleworld.meusgastos.core.network.dto.RemoteExpense
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    date = date.toEpochDay(),
    amount = amount?.toPlainString(),
    paymentMethod = paymentMethod?.name,
    category = category.name,
    place = place,
    description = description,
)

/**
 * [categories]: Áreas do celular, pelo nome em minúsculas. Um gasto cuja Área não está na
 * lista (ex.: escrita à mão na planilha) aparece com o fundo cinza padrão.
 */
fun ExpenseEntity.toDomain(categories: Map<String, ExpenseCategory>): Expense = Expense(
    id = id,
    date = LocalDate.ofEpochDay(date),
    // Linhas sem preço (ex.: ressarcimento) têm amount null ou vazio.
    amount = amount?.takeIf { it.isNotEmpty() }?.let(::BigDecimal),
    paymentMethod = paymentMethod?.let { PaymentMethod.valueOf(it) },
    category = categories[category.lowercase()] ?: unknownCategory(category),
    place = place,
    description = description,
    requiresReimbursement = false,
    reimbursementPerson = null,
)

/**
 * Linha na ordem das colunas da planilha: Data, Valor, Forma, Área, Local, Descrição.
 * Data e valor seguem o padrão pt-BR: mês abreviado em português do Brasil e vírgula decimal
 * ("12,34"), que a planilha com localidade Brasil entende como número. Na base local o
 * valor continua guardado com ponto (formato do BigDecimal).
 */
fun ExpenseEntity.toSheetRow(): List<String> = listOf(
    LocalDate.ofEpochDay(date).toSheetDate(),
    amount.orEmpty().replace('.', ','),
    paymentMethod?.let { PaymentMethod.valueOf(it).label }.orEmpty(),
    category,
    place,
    description,
)

/** Data no formato enviado à planilha: "08/dez/2026" (mês abreviado em pt-BR). */
internal fun LocalDate.toSheetDate(): String = format(SHEET_DATE_FORMATTER)

private val SHEET_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MMM/yyyy", Locale("pt", "BR"))

/**
 * Converte uma linha lida da planilha numa entidade já marcada como sincronizada.
 * Devolve null (linha ignorada) se a data for inválida ou se a forma de pagamento estiver
 * preenchida com algo que não seja uma das opções do app. Forma e preço vazios são
 * aceitos (ex.: linha de ressarcimento) e ficam null. A Área é guardada como está na
 * planilha, mesmo que não esteja na lista de Áreas.
 */
fun RemoteExpense.toSyncedEntityOrNull(): ExpenseEntity? {
    val parsedDate = try {
        date?.let(LocalDate::parse)
    } catch (e: DateTimeParseException) {
        null
    } ?: return null

    val paymentMethodLabel = paymentMethod?.trim().orEmpty()
    val parsedPaymentMethod = if (paymentMethodLabel.isEmpty()) {
        null
    } else {
        PaymentMethod.entries
            .firstOrNull { it.label.equals(paymentMethodLabel, ignoreCase = true) }
            ?: return null
    }

    return ExpenseEntity(
        date = parsedDate.toEpochDay(),
        amount = amount?.let {
            BigDecimal.valueOf(it).setScale(2, RoundingMode.HALF_UP).toPlainString()
        },
        paymentMethod = parsedPaymentMethod?.name,
        category = category?.trim().orEmpty(),
        place = place.orEmpty(),
        description = description.orEmpty(),
        synced = true,
    )
}

/** Áreas indexadas pelo nome em minúsculas, para [toDomain]. */
fun List<ExpenseCategory>.byLowercaseName(): Map<String, ExpenseCategory> =
    associateBy { it.name.lowercase() }
