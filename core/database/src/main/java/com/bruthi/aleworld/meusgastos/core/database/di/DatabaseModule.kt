package com.bruthi.aleworld.meusgastos.core.database.di

import android.content.Context
import androidx.room.Room
import com.bruthi.aleworld.meusgastos.core.database.AppDatabase
import com.bruthi.aleworld.meusgastos.core.database.CredentialsDao
import com.bruthi.aleworld.meusgastos.core.database.ExpenseDao
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_1_2
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_2_3
import com.bruthi.aleworld.meusgastos.core.database.MIGRATION_3_4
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
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun provideExpenseDao(database: AppDatabase): ExpenseDao = database.expenseDao()

    @Provides
    fun provideCredentialsDao(database: AppDatabase): CredentialsDao = database.credentialsDao()
}
