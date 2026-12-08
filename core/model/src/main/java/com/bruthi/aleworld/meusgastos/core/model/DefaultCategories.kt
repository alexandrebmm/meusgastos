package com.bruthi.aleworld.meusgastos.core.model

/**
 * Áreas iniciais, as mesmas que o Apps Script grava nas colunas C/D/E quando estão vazias (ver
 * `DEFAULT_CATEGORY_COLORS` no `apps-script/Code.gs`). O banco local começa com elas até a
 * primeira sincronização trazer a lista da planilha. Também servem de dados para previews
 * e testes.
 */
object DefaultCategories {
    val FOOD = ExpenseCategory("Alimentação", 0xFF3D85C6, 0xFFFFFFFF)     // azul-escuro 1
    val COMMUNICATION = ExpenseCategory("Comunicação", 0xFF660000, 0xFFFFFFFF) // vermelho-escuro 3
    val DOCUMENTS = ExpenseCategory("Documentos", 0xFF783F04, 0xFFFFFFFF) // laranja-escuro 3
    val EDUCATION = ExpenseCategory("Educação", 0xFF38761D, 0xFFFFFFFF)   // verde-escuro 2
    val OFFICE = ExpenseCategory("Escritório", 0xFF134F5C, 0xFFFFFFFF)    // ciano-escuro 2
    val SNACK = ExpenseCategory("Lanche", 0xFFCC0000, 0xFFFFFFFF)         // vermelho-escuro 1
    val LEISURE = ExpenseCategory("Lazer", 0xFF00BE00, 0xFFFFFFFF)
    val HOUSING = ExpenseCategory("Moradia", 0xFF7F6000, 0xFFFFFFFF)      // amarelo-escuro 3
    val OBJECTS = ExpenseCategory("Objetos", 0xFF6F7E1F, 0xFFFFFFFF)
    val OTHER = ExpenseCategory("Outro", 0xFFFF9900, 0xFFFFFFFF)          // laranja
    val GIFT = ExpenseCategory("Presente", 0xFF00FFFF, 0xFF000000)        // ciano, letra preta
    val PENSION = ExpenseCategory("Previdência", 0xFF674EA7, 0xFFFFFFFF)  // roxo-escuro 1
    val HEALTH = ExpenseCategory("Saúde", 0xFFCC4125, 0xFFFFFFFF)         // vermelho-cereja-claro 1
    val TRANSPORT = ExpenseCategory("Transporte", 0xFF073763, 0xFFFFFFFF) // azul-escuro 3
    val CLOTHING = ExpenseCategory("Vestuário", 0xFF666666, 0xFFFFFFFF)   // cinza-escuro 3
    val TRAVEL = ExpenseCategory("Viagem", 0xFFFF00FF, 0xFFFFFFFF)        // magenta

    /** Todas, em ordem alfabética (a mesma ordem da coluna C inicial). */
    val all: List<ExpenseCategory> = listOf(
        FOOD, COMMUNICATION, DOCUMENTS, EDUCATION, OFFICE, SNACK, LEISURE, HOUSING,
        OBJECTS, OTHER, GIFT, PENSION, HEALTH, TRANSPORT, CLOTHING, TRAVEL,
    )
}
