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
