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
