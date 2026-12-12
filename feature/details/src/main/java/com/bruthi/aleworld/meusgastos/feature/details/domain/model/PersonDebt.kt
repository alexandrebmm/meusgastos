package com.bruthi.aleworld.meusgastos.feature.details.domain.model

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Um ressarcimento ainda não recebido: [place] e [date] são os do gasto original.
 * [amount] é quanto a pessoa deve devolver, confirmado ao adicionar o gasto ou ao cobrar;
 * null enquanto não for confirmado ("a confirmar"). [originalAmount] é o valor do gasto
 * original (o máximo que dá para cobrar), ou null se ele não estiver no celular.
 */
data class PendingReimbursement(
    val id: Long,
    val date: LocalDate,
    val place: String,
    val amount: BigDecimal?,
    val originalAmount: BigDecimal? = null,
)

/**
 * Quanto [person] deve: a soma dos [items] com valor confirmado ([total]). [items] vai do
 * mais antigo para o mais recente.
 */
data class PersonDebt(
    val person: String,
    val total: BigDecimal,
    val items: List<PendingReimbursement>,
) {
    /** Ressarcimentos ainda sem valor confirmado (não entram em [total]). */
    val unknownAmountCount: Int get() = items.count { it.amount == null }
}
