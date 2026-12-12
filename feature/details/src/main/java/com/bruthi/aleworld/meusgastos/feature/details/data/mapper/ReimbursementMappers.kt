package com.bruthi.aleworld.meusgastos.feature.details.data.mapper

import com.bruthi.aleworld.meusgastos.core.database.PendingReimbursementRow
import com.bruthi.aleworld.meusgastos.core.model.REIMBURSEMENT_PLACE_PREFIX
import com.bruthi.aleworld.meusgastos.core.model.isReimbursementPlace
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PendingReimbursement
import com.bruthi.aleworld.meusgastos.feature.details.domain.model.PersonDebt
import java.math.BigDecimal

/**
 * Nome (vazio) usado quando a linha é só "ressarcimento", sem a pessoa; a tela mostra
 * "Sem nome" (ver `PersonDebt.personName()`).
 */
const val UNKNOWN_PERSON = ""

/**
 * Agrupa as linhas de ressarcimento sem valor ([rows]) por pessoa (o nome depois de
 * "ressarcimento" no Local, sem diferenciar maiúsculas). Cada item usa a data e o Local do
 * gasto original (sem ele, a data da linha e a Descrição, que guarda o Local do gasto) e,
 * como valor, o que a pessoa deve devolver já confirmado (sem ele, "a confirmar", que não
 * soma no total). Linhas que não são de ressarcimento ficam de fora.
 */
fun pendingDebts(rows: List<PendingReimbursementRow>): List<PersonDebt> =
    rows
        .filter { isReimbursementPlace(it.place) }
        .groupBy { personOf(it.place).lowercase() }
        .values
        .map { group ->
            val items = group
                .map { row ->
                    PendingReimbursement(
                        id = row.id,
                        date = row.originalDate ?: row.date,
                        place = row.originalPlace?.takeIf(String::isNotBlank) ?: row.description,
                        // Gravado negativo; aqui é o quanto a pessoa deve (positivo).
                        amount = row.expectedAmount?.toBigDecimalOrNull()?.abs(),
                        originalAmount = row.originalAmount?.toBigDecimalOrNull(),
                    )
                }
                .sortedWith(compareBy<PendingReimbursement> { it.date }.thenBy { it.id })
            PersonDebt(
                person = personOf(group.first().place),
                total = items.mapNotNull { it.amount }.fold(BigDecimal.ZERO, BigDecimal::add),
                items = items,
            )
        }
        .sortedWith(compareByDescending<PersonDebt> { it.total }.thenBy { it.person.lowercase() })

/** "ressarcimento Thiago" → "Thiago". */
fun personOf(place: String): String =
    place.trim()
        .drop(REIMBURSEMENT_PLACE_PREFIX.length)
        .trim()
        .ifEmpty { UNKNOWN_PERSON }
