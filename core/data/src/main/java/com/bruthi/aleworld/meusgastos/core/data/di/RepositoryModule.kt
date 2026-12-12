package com.bruthi.aleworld.meusgastos.core.data.di

import com.bruthi.aleworld.meusgastos.core.data.backup.BackupRepository
import com.bruthi.aleworld.meusgastos.core.data.backup.RoomBackupRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.BudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.MonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.PlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.RecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.ReimbursementRepository
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.DataStoreUserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepositoryImpl
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomBudgetRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomCategoryRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomCredentialsRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomMonthlyTotalRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomPaymentMethodRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomPlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomRecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.RoomReimbursementRepository
import com.bruthi.aleworld.meusgastos.core.network.AppsScriptUrlProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    abstract fun bindUserPreferencesRepository(
        impl: DataStoreUserPreferencesRepository,
    ): UserPreferencesRepository

    /** A URL das Configurações fica no mesmo DataStore das preferências. */
    @Binds
    abstract fun bindAppsScriptUrlProvider(
        impl: DataStoreUserPreferencesRepository,
    ): AppsScriptUrlProvider

    @Binds
    abstract fun bindCredentialsRepository(impl: RoomCredentialsRepository): CredentialsRepository

    @Binds
    abstract fun bindCategoryRepository(impl: RoomCategoryRepository): CategoryRepository

    @Binds
    abstract fun bindPaymentMethodRepository(
        impl: RoomPaymentMethodRepository,
    ): PaymentMethodRepository

    @Binds
    abstract fun bindMonthlyTotalRepository(
        impl: RoomMonthlyTotalRepository,
    ): MonthlyTotalRepository

    @Binds
    abstract fun bindPlaceSuggestionRepository(
        impl: RoomPlaceSuggestionRepository,
    ): PlaceSuggestionRepository

    @Binds
    abstract fun bindRecurringExpenseRepository(
        impl: RoomRecurringExpenseRepository,
    ): RecurringExpenseRepository

    @Binds
    abstract fun bindBudgetRepository(impl: RoomBudgetRepository): BudgetRepository

    @Binds
    abstract fun bindReimbursementRepository(impl: RoomReimbursementRepository): ReimbursementRepository

    @Binds
    abstract fun bindBackupRepository(impl: RoomBackupRepository): BackupRepository
}
