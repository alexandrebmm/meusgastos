package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Versões:
 * - 1: tabela de gastos (expenses);
 * - 2: tabela de credenciais (credentials) — ver [MIGRATION_1_2];
 * - 3: ligação do ressarcimento ao gasto original — ver [MIGRATION_2_3];
 * - 4: nomes das Áreas e Formas gravados em inglês — ver [MIGRATION_3_4];
 * - 5: Áreas configuráveis, na tabela `categories` — ver [MIGRATION_4_5].
 */
@Database(
    entities = [ExpenseEntity::class, CredentialsEntity::class, CategoryEntity::class],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun credentialsDao(): CredentialsDao
    abstract fun categoryDao(): CategoryDao
}
