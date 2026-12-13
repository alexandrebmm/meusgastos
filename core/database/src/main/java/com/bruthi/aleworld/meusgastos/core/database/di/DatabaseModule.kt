package com.bruthi.aleworld.meusgastos.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bruthi.aleworld.meusgastos.core.database.AppDatabase
import com.bruthi.aleworld.meusgastos.core.database.BackupDao
import com.bruthi.aleworld.meusgastos.core.database.BudgetDao
import com.bruthi.aleworld.meusgastos.core.database.CategoryDao
import com.bruthi.aleworld.meusgastos.core.database.CredentialsDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_10_11
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_11_12
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_12_13
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_13_14
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_14_15
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_1_2
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_2_3
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_3_4
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_4_5
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_5_6
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_6_7
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_7_8
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_8_9
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_9_10
import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodDao
import com.bruthi.aleworld.meusgastos.core.database.PendingOperationDao
import com.bruthi.aleworld.meusgastos.core.database.RecurringExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.SheetMonthDao
import com.bruthi.aleworld.meusgastos.core.database.insertDefaultCategories
import com.bruthi.aleworld.meusgastos.core.database.insertDefaultPaymentMethods
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "meusgastos.db")
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
                MIGRATION_11_12,
                MIGRATION_12_13,
                MIGRATION_13_14,
                MIGRATION_14_15,
            )
            // Instalação nova: começa com as Áreas e Formas iniciais, até a primeira
            // sincronização.
            .addCallback(
                object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        insertDefaultCategories(db)
                        insertDefaultPaymentMethods(db)
                    }
                },
            )
            .build()

    @Provides
    fun provideExpenseDao(database: AppDatabase): ExpenseDao = database.expenseDao()

    @Provides
    fun provideCredentialsDao(database: AppDatabase): CredentialsDao = database.credentialsDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun providePaymentMethodDao(database: AppDatabase): PaymentMethodDao =
        database.paymentMethodDao()

    @Provides
    fun provideSheetMonthDao(database: AppDatabase): SheetMonthDao = database.sheetMonthDao()

    @Provides
    fun provideRecurringExpenseDao(database: AppDatabase): RecurringExpenseDao =
        database.recurringExpenseDao()

    @Provides
    fun provideBudgetDao(database: AppDatabase): BudgetDao = database.budgetDao()

    @Provides
    fun provideBackupDao(database: AppDatabase): BackupDao = database.backupDao()

    @Provides
    fun providePendingOperationDao(database: AppDatabase): PendingOperationDao =
        database.pendingOperationDao()
}
