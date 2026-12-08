package com.bruthi.aleworld.meusgastos.core.network.dto

/** Código devolvido quando a linha de ressarcimento não é encontrada na aba do mês. */
const val ERROR_CODE_NOT_FOUND = "NOT_FOUND"

/**
 * POST que preenche Data, Preço e Forma de uma linha de ressarcimento já enviada. A linha
 * é localizada na aba [month] pela Data, Área, Local e Descrição (com Preço e Forma
 * vazios).
 */
data class SettleReimbursementRequest(
    /** Senha da célula B3. */
    val token: String,
    /** Nome da aba, ex.: "dezembro/2026". */
    val month: String,
    /** Data no formato ISO (yyyy-MM-dd). */
    val date: String,
    /** Rótulo da Área, como está na planilha. */
    val category: String,
    val place: String,
    val description: String,
    /** Valor com vírgula decimal, ex.: "12,34". */
    val amount: String,
    /** Rótulo da Forma, como está na planilha. */
    val paymentMethod: String,
    /** Nova data (hoje), no formato da planilha: "08/dez/2026". */
    val newDate: String,
    /** Aba da nova data, ex.: "dezembro/2026"; se for outra, a linha muda de aba. */
    val newMonth: String,
    val action: String = "settleReimbursement",
)

data class SettleReimbursementResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED], [ERROR_CODE_NOT_FOUND] ou null. */
    val code: String? = null,
)
