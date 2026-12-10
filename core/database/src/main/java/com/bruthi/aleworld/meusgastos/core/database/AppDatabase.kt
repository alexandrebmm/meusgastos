package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Versões:
 * - 1: tabela de gastos (expenses);
 * - 2: tabela de credenciais (credentials) — ver [MIGRATION_1_2];
 * - 3: ligação do ressarcimento ao gasto original — ver [MIGRATION_2_3];
 * - 4: nomes das Áreas e Formas gravados em inglês — ver [MIGRATION_3_4];
 * - 5: Áreas configuráveis, na tabela `categories` — ver [MIGRATION_4_5];
 * - 6: Formas configuráveis, na tabela `payment_methods` — ver [MIGRATION_5_6];
 * - 7: abas de mês da planilha, na tabela `sheet_months` — ver [MIGRATION_6_7];
 * - 8: ID da linha na planilha e edição pendente nos gastos — ver [MIGRATION_7_8].
 */
@Database(
    entities = [
        ExpenseEntity::class,
        CredentialsEntity::class,
        CategoryEntity::class,
        PaymentMethodEntity::class,
        SheetMonthEntity::class,
    ],
    version = 8,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun credentialsDao(): CredentialsDao
    abstract fun categoryDao(): CategoryDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun sheetMonthDao(): SheetMonthDao
}
