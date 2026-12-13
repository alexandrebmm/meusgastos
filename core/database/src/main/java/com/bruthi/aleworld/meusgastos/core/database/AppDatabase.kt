package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Versões:
 * - 1: tabela de gastos (expenses);
 * - 2: tabela de credenciais (credentials) — ver [MIGRATION_1_2];
 * - 3: ligação do ressarcimento ao gasto original — ver [MIGRATION_2_3];
 * - 4: nomes das Áreas e Formas gravados em inglês — ver [MIGRATION_3_4];
 * - 5: Áreas configuráveis, na tabela `categories` — ver [MIGRATION_4_5];
 * - 6: Formas configuráveis, na tabela `payment_methods` — ver [MIGRATION_5_6];
 * - 7: abas de mês da planilha, na tabela `sheet_months` — ver [MIGRATION_6_7];
 * - 8: ID da linha na planilha e edição pendente nos gastos — ver [MIGRATION_7_8];
 * - 9: data dos gastos como texto "yyyy-MM-dd" em vez de epoch-day — ver [MIGRATION_8_9];
 * - 10: `createdAt` dos gastos como texto "yyyy-MM-dd HH:mm:ss.SSS" em vez de
 *   milissegundos — ver [MIGRATION_9_10];
 * - 11: gastos recorrentes, na tabela `recurring_expenses` — ver [MIGRATION_10_11];
 * - 12: orçamento mensal por Área, na tabela `budgets` — ver [MIGRATION_11_12];
 * - 13: valor a devolver nos ressarcimentos (`expectedReimbursement`) — ver [MIGRATION_12_13];
 * - 14: fila de operações a enviar à planilha (`pending_operations`) — ver [MIGRATION_13_14];
 * - 15: meses encerrados (`sheet_months.closed`) — ver [MIGRATION_14_15].
 */
@Database(
    entities = [
        ExpenseEntity::class,
        CredentialsEntity::class,
        CategoryEntity::class,
        PaymentMethodEntity::class,
        SheetMonthEntity::class,
        RecurringExpenseEntity::class,
        BudgetEntity::class,
        PendingOperationEntity::class,
    ],
    version = 15,
    exportSchema = false,
)
@TypeConverters(LocalDateConverter::class, LocalDateTimeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun credentialsDao(): CredentialsDao
    abstract fun categoryDao(): CategoryDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun sheetMonthDao(): SheetMonthDao
    abstract fun recurringExpenseDao(): RecurringExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun backupDao(): BackupDao
    abstract fun pendingOperationDao(): PendingOperationDao
}
