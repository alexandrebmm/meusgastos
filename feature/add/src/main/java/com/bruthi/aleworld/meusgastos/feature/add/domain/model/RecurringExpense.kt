package com.bruthi.aleworld.meusgastos.feature.add.domain.model

import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

/** O que o app faz no dia de um gasto recorrente. */
enum class RecurringMode {
    /** Grava o gasto sozinho (ex.: renda, com valor fixo). */
    AUTO,

    /** Só lembra, com uma notificação que abre "Adicionar" já preenchido (ex.: luz). */
    REMIND,
}

/**
 * Gasto que se repete todo mês no dia [dayOfMonth] (1 a 31; em meses mais curtos, vale o
 * último dia). Fica só no celular; os gastos lançados a partir dele vão para a planilha
 * como qualquer outro.
 *
 * [amount] é obrigatório em [RecurringMode.AUTO] e opcional em [RecurringMode.REMIND].
 * [lastHandledMonth] é o último mês em que o app já lançou ou lembrou este gasto (null se
 * nunca).
 */
data class RecurringExpense(
    val id: Long = 0L,
    val dayOfMonth: Int,
    val amount: BigDecimal?,
    val paymentMethod: PaymentMethod,
    val category: ExpenseCategory,
    val place: String,
    val description: String,
    val mode: RecurringMode,
    val lastHandledMonth: YearMonth? = null,
)

/** Menor e maior dia que pode ser escolhido. */
const val MIN_RECURRING_DAY = 1
const val MAX_RECURRING_DAY = 31

/** Data do gasto em [month]: o [RecurringExpense.dayOfMonth] ou, se o mês for mais curto, o último dia. */
fun RecurringExpense.dueDate(month: YearMonth): LocalDate = dueDate(dayOfMonth, month)

/** Mesma regra de [RecurringExpense.dueDate], a partir só do dia. */
fun dueDate(dayOfMonth: Int, month: YearMonth): LocalDate =
    month.atDay(dayOfMonth.coerceIn(MIN_RECURRING_DAY, month.lengthOfMonth()))

/**
 * true se o gasto deve ser lançado ou lembrado em [today]: o dia dele no mês atual já
 * chegou e o mês atual ainda não foi tratado. Só o mês atual conta: meses anteriores que
 * passaram sem o app rodar não são lançados depois.
 */
fun RecurringExpense.isDue(today: LocalDate): Boolean {
    val month = YearMonth.from(today)
    return lastHandledMonth != month && !today.isBefore(dueDate(month))
}

/**
 * [RecurringExpense.lastHandledMonth] de um gasto recorrente recém-cadastrado: se o dia
 * dele neste mês já passou, o mês atual conta como tratado e ele começa no mês que vem
 * (assim o app não lança um gasto do começo do mês que talvez já tenha sido lançado à mão).
 * Se o dia é hoje ou ainda vai chegar, null: ele vale já este mês.
 */
fun firstHandledMonth(dayOfMonth: Int, today: LocalDate): YearMonth? {
    val month = YearMonth.from(today)
    return if (dueDate(dayOfMonth, month).isBefore(today)) month else null
}
