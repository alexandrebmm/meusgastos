package com.bruthi.aleworld.meusgastos.core.network.dto

/** Código devolvido ao tentar remover Formas que ainda aparecem em gastos da planilha. */
const val ERROR_CODE_PAYMENT_METHOD_IN_USE = "PAYMENT_METHOD_IN_USE"

/**
 * Uma Forma da aba Configurações: nome (coluna F), cor de fundo (G) e da letra (H), em
 * "#rrggbb", e as caixas de seleção "Aceita ressarcimento" (I) e "Esconde ressarcimento" (J).
 */
data class RemotePaymentMethod(
    val name: String?,
    val background: String?,
    val fontColor: String?,
    val acceptsReimbursement: Boolean? = null,
    val hidesReimbursement: Boolean? = null,
)

/** POST que lê as Formas das colunas F a J. [token] é a senha da célula B2. */
data class GetPaymentMethodsRequest(
    val token: String,
    val action: String = "getPaymentMethods",
)

/**
 * POST que substitui a lista inteira de Formas nas colunas F a J (adicionar ou remover é
 * sempre mandar a lista nova). [token] é a senha da célula B2.
 */
data class SetPaymentMethodsRequest(
    val token: String,
    val paymentMethods: List<RemotePaymentMethod>,
    val action: String = "setPaymentMethods",
)

/** Resposta das ações de Formas. [paymentMethods] é a lista que ficou gravada na planilha. */
data class PaymentMethodsResponse(
    val ok: Boolean,
    val error: String? = null,
    /** [ERROR_CODE_UNAUTHORIZED], [ERROR_CODE_PAYMENT_METHOD_IN_USE] ou null. */
    val code: String? = null,
    val paymentMethods: List<RemotePaymentMethod>? = null,
    /** Com [ERROR_CODE_PAYMENT_METHOD_IN_USE]: as Formas que ainda aparecem em gastos. */
    val inUse: List<String>? = null,
)
