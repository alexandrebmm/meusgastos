package com.bruthi.aleworld.meusgastos.core.data.di

import com.bruthi.aleworld.meusgastos.core.data.repository.DataStoreUserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepository
import com.bruthi.aleworld.meusgastos.core.data.repository.ExpenseRepositoryImpl
import com.bruthi.aleworld.meusgastos.core.data.repository.UserPreferencesRepository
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
}
