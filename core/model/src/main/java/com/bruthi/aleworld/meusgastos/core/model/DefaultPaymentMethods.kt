package com.bruthi.aleworld.meusgastos.core.model

/**
 * Formas iniciais, as mesmas que o Apps Script grava nas colunas F a J quando estão vazias
 * (ver `DEFAULT_PAYMENT_METHODS` no `apps-script/Code.gs`). O banco local começa com elas
 * até a primeira sincronização trazer a lista da planilha. Também servem de dados para
 * previews e testes.
 */
object DefaultPaymentMethods {
    val ACTIVOBANK = PaymentMethod(
        name = "ActivoBank",
        backgroundColor = 0xFFC9DAF8, // azul-centáurea-claro 3
        contentColor = 0xFF000000,
        acceptsReimbursement = true,
    )
    val REVOLUT = PaymentMethod(
        name = "Revolut",
        backgroundColor = 0xFFB7B7B7, // cinza-escuro 1
        contentColor = 0xFF000000,
        acceptsReimbursement = true,
    )
    val COVERFLEX = PaymentMethod(
        name = "Coverflex",
        backgroundColor = 0xFFE06666, // vermelho-claro 1
        contentColor = 0xFFFFFFFF,
    )
    val THIAGO = PaymentMethod(
        name = "Thiago",
        backgroundColor = 0xFFFCE8B2,
        contentColor = 0xFF000000,
        hidesReimbursement = true,
    )
    val MONTEPIO = PaymentMethod(
        name = "Montepio",
        backgroundColor = 0xFFFFD966, // amarelo-claro 1
        contentColor = 0xFF000000,
        acceptsReimbursement = true,
    )
    val CASH = PaymentMethod(
        name = "Dinheiro",
        backgroundColor = 0xFF93C47D, // verde-claro 1
        contentColor = 0xFF000000,
    )

    /** Todas, na ordem inicial da planilha (a primeira vem marcada ao adicionar um gasto). */
    val all: List<PaymentMethod> = listOf(ACTIVOBANK, REVOLUT, COVERFLEX, THIAGO, MONTEPIO, CASH)
}
