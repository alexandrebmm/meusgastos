package com.bruthi.aleworld.meusgastos.core.model

/**
 * O nome da constante (ex.: [CASH]) é gravado no banco local; o [label] é o texto
 * exibido no app e escrito na planilha. Ao renomear uma constante, crie uma migração
 * do Room que atualize os valores gravados (ver MIGRATION_3_4).
 */
enum class PaymentMethod(val label: String) {
    ACTIVOBANK("ActivoBank"),
    REVOLUT("Revolut"),
    COVERFLEX("Coverflex"),
    THIAGO("Thiago"),
    MONTEPIO("Montepio"),
    CASH("Dinheiro")
}
