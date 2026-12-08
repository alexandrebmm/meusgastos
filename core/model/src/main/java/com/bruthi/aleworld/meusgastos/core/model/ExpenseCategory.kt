package com.bruthi.aleworld.meusgastos.core.model

/**
 * O nome da constante (ex.: [LEISURE]) é gravado no banco local; o [label] é o texto
 * exibido no app e escrito na planilha. Ao renomear uma constante, crie uma migração
 * do Room que atualize os valores gravados (ver MIGRATION_3_4).
 */
enum class ExpenseCategory(val label: String) {
    FOOD("Alimentação"),
    COMMUNICATION("Comunicação"),
    DOCUMENTS("Documentos"),
    EDUCATION("Educação"),
    OFFICE("Escritório"),
    SNACK("Lanche"),
    LEISURE("Lazer"),
    HOUSING("Moradia"),
    OTHER("Outro"),
    OBJECTS("Objetos"),
    GIFT("Presente"),
    PENSION("Previdência"),
    HEALTH("Saúde"),
    TRANSPORT("Transporte"),
    CLOTHING("Vestuário"),
    TRAVEL("Viagem"),
}
