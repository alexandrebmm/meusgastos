package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Versão 1 → 2: cria a tabela de credenciais, sem tocar nos gastos já gravados. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `credentials` (
                `id` INTEGER NOT NULL,
                `login` TEXT NOT NULL,
                `password` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
    }
}

/**
 * Versão 2 → 3: coluna `reimbursementOfId` em `expenses`, chave estrangeira para o gasto
 * original de uma linha de ressarcimento. Começa vazia: a ligação das linhas já
 * sincronizadas é refeita na próxima leitura da planilha.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `expenses` ADD COLUMN `reimbursementOfId` INTEGER " +
                "REFERENCES `expenses`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_reimbursementOfId` " +
                "ON `expenses` (`reimbursementOfId`)",
        )
    }
}

/**
 * Versão 3 → 4: as constantes de [com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory]
 * e [com.bruthi.aleworld.meusgastos.core.model.PaymentMethod] passaram a ter nomes em inglês.
 * Como o banco guarda o nome da constante, os valores já gravados são convertidos aqui.
 * Os rótulos (o que aparece no app e na planilha) não mudaram.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        renameValues(db, column = "category", renames = CATEGORY_RENAMES_3_4)
        renameValues(db, column = "paymentMethod", renames = PAYMENT_METHOD_RENAMES_3_4)
    }
}

/** Nome antigo (em português) → nome novo (em inglês) das Áreas. */
private val CATEGORY_RENAMES_3_4 = mapOf(
    "ALIMENTACAO" to "FOOD",
    "COMUNICACAO" to "COMMUNICATION",
    "DOCUMENTOS" to "DOCUMENTS",
    "EDUCACAO" to "EDUCATION",
    "ESCRITORIO" to "OFFICE",
    "LANCHE" to "SNACK",
    "LAZER" to "LEISURE",
    "MORADIA" to "HOUSING",
    "OUTRO" to "OTHER",
    "OBJETOS" to "OBJECTS",
    "PRESENTE" to "GIFT",
    "PREVIDENCIA" to "PENSION",
    "SAUDE" to "HEALTH",
    "TRANSPORTE" to "TRANSPORT",
    "VESTUARIO" to "CLOTHING",
    "VIAGEM" to "TRAVEL",
)

/** Nome antigo (em português) → nome novo (em inglês) das Formas. */
private val PAYMENT_METHOD_RENAMES_3_4 = mapOf(
    "DINHEIRO" to "CASH",
)

private fun renameValues(db: SupportSQLiteDatabase, column: String, renames: Map<String, String>) {
    renames.forEach { (old, new) ->
        db.execSQL("UPDATE `expenses` SET `$column` = ? WHERE `$column` = ?", arrayOf(new, old))
    }
}
