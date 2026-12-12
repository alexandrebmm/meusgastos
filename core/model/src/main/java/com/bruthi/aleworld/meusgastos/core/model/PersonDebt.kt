package com.bruthi.aleworld.meusgastos.core.model

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Um ressarcimento ainda não recebido: [place] e [date] são os do gasto original e [amount]
 * o valor dele (o quanto a pessoa deve), ou null se o gasto original não estiver no celular
 * (ex.: linha de ressarcimento sem ligação, vinda da planilha).
 */
data class PendingReimbursement(
    val id: Long,
    val date: LocalDate,
    val place: String,
    val amount: BigDecimal?,
)

/**
 * Quanto [person] deve: a soma dos [items] com valor ([total]). [items] vai do mais antigo
 * para o mais recente.
 */
data class PersonDebt(
    val person: String,
    val total: BigDecimal,
    val items: List<PendingReimbursement>,
) {
    /** Ressarcimentos sem valor conhecido (não entram em [total]). */
    val unknownAmountCount: Int get() = items.count { it.amount == null }
}
