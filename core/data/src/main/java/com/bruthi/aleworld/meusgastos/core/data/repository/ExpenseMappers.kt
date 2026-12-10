package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.ExpenseEntity
import com.bruthi.aleworld.meusgastos.core.model.Expense
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.unknownCategory
import com.bruthi.aleworld.meusgastos.core.model.unknownPaymentMethod
import com.bruthi.aleworld.meusgastos.core.network.dto.RemoteExpense
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.UUID

/** Gasto novo: já nasce com o ID da linha da planilha ([ExpenseEntity.remoteId]). */
fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    remoteId = UUID.randomUUID().toString(),
    date = date.toEpochDay(),
    amount = amount?.toPlainString(),
    paymentMethod = paymentMethod?.name,
    category = category.name,
    place = place,
    description = description,
)

/**
 * [categories] e [paymentMethods]: Áreas e Formas do celular, pelo nome em minúsculas. Um
 * gasto cuja Área ou Forma não está na lista (ex.: escrita à mão na planilha) aparece com
 * o fundo cinza padrão.
 */
fun ExpenseEntity.toDomain(
    categories: Map<String, ExpenseCategory>,
    paymentMethods: Map<String, PaymentMethod>,
): Expense = Expense(
    id = id,
    date = LocalDate.ofEpochDay(date),
    // Linhas sem preço (ex.: ressarcimento) têm amount null ou vazio.
    amount = amount?.takeIf { it.isNotEmpty() }?.let(::BigDecimal),
    paymentMethod = paymentMethod?.takeIf { it.isNotEmpty() }?.let { name ->
        paymentMethods[name.lowercase()] ?: unknownPaymentMethod(name)
    },
    category = categories[category.lowercase()] ?: unknownCategory(category),
    place = place,
    description = description,
    requiresReimbursement = false,
    reimbursementPerson = null,
    isPendingSync = !synced || editPending,
)

/**
 * Linha na ordem das colunas da planilha: Data, Valor, Forma, Área, Local, Descrição e,
 * com [withId], o ID (coluna H; vazio para o script gerar um).
 * Data e valor seguem o padrão pt-BR: mês abreviado em português do Brasil e vírgula decimal
 * ("12,34"), que a planilha com localidade Brasil entende como número. Na base local o
 * valor continua guardado com ponto (formato do BigDecimal).
 */
fun ExpenseEntity.toSheetRow(withId: Boolean = true): List<String> = listOfNotNull(
    LocalDate.ofEpochDay(date).toSheetDate(),
    amount.orEmpty().replace('.', ','),
    paymentMethod.orEmpty(),
    category,
    place,
    description,
    if (withId) remoteId.orEmpty() else null,
)

/** Data no formato enviado à planilha: "08/dez/2026" (mês abreviado em pt-BR). */
internal fun LocalDate.toSheetDate(): String = format(SHEET_DATE_FORMATTER)

private val SHEET_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MMM/yyyy", Locale("pt", "BR"))

/**
 * Converte uma linha lida da planilha numa entidade já marcada como sincronizada.
 * Devolve null (linha ignorada) se a data for inválida. Forma e preço vazios são aceitos
 * (ex.: linha de ressarcimento) e ficam null. Forma e Área são guardadas como estão na
 * planilha, mesmo que não estejam nas listas das Configurações.
 */
fun RemoteExpense.toSyncedEntityOrNull(): ExpenseEntity? {
    val parsedDate = try {
        date?.let(LocalDate::parse)
    } catch (e: DateTimeParseException) {
        null
    } ?: return null

    return ExpenseEntity(
        remoteId = id?.trim()?.takeIf { it.isNotEmpty() },
        date = parsedDate.toEpochDay(),
        amount = amount?.let {
            BigDecimal.valueOf(it).setScale(2, RoundingMode.HALF_UP).toPlainString()
        },
        paymentMethod = paymentMethod?.trim()?.takeIf { it.isNotEmpty() },
        category = category?.trim().orEmpty(),
        place = place.orEmpty(),
        description = description.orEmpty(),
        synced = true,
    )
}

/** Áreas indexadas pelo nome em minúsculas, para [toDomain]. */
fun List<ExpenseCategory>.byLowercaseName(): Map<String, ExpenseCategory> =
    associateBy { it.name.lowercase() }
