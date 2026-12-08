package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Versões:
 * - 1: tabela de gastos (expenses);
 * - 2: tabela de credenciais (credentials) — ver [MIGRATION_1_2].
 */
@Database(
    entities = [ExpenseEntity::class, CredentialsEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun credentialsDao(): CredentialsDao
}
