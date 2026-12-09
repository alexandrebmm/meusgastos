package com.bruthi.aleworld.meusgastos.core.model

/**
 * Forma de pagamento de um gasto. As Formas são do usuário: ele as adiciona e remove na
 * tela de Configurações, e elas ficam na aba Configurações da planilha (colunas F a J, que
 * mandam na lista) e na tabela `payment_methods` do celular.
 *
 * [name] é o texto exibido no app e gravado na coluna Forma da planilha; também é o que o
 * banco local guarda em cada gasto. Cores em ARGB (0xFFRRGGBB): [backgroundColor] é o
 * fundo (coluna G) e [contentColor] a cor da letra (coluna H).
 *
 * @property acceptsReimbursement a Forma pode receber um ressarcimento (coluna I).
 * @property hidesReimbursement com essa Forma, a tela de adicionar esconde o campo
 * "Requer ressarcimento?" (coluna J), ex.: a Forma de quem já vai pagar o gasto.
 */
data class PaymentMethod(
    val name: String,
    val backgroundColor: Long,
    val contentColor: Long,
    val acceptsReimbursement: Boolean = false,
    val hidesReimbursement: Boolean = false,
) {
    /** Texto exibido: o próprio nome. */
    val label: String get() = name
}

/**
 * Forma que não está na lista (ex.: um gasto antigo cuja Forma foi escrita à mão na
 * planilha): fundo cinza e a letra que mais contrasta, sem aceitar nem esconder
 * ressarcimento.
 */
fun unknownPaymentMethod(name: String): PaymentMethod = PaymentMethod(
    name = name,
    backgroundColor = DEFAULT_CATEGORY_BACKGROUND,
    contentColor = contrastingContentColor(DEFAULT_CATEGORY_BACKGROUND),
)
