package com.bruthi.aleworld.meusgastos.feature.add.di

import com.bruthi.aleworld.meusgastos.core.data.domain.service.RecurringExpensesTrigger
import com.bruthi.aleworld.meusgastos.feature.add.data.receipt.MlKitReceiptTextReader
import com.bruthi.aleworld.meusgastos.feature.add.data.recurring.RecurringExpenseScheduler
import com.bruthi.aleworld.meusgastos.feature.add.data.repository.RoomPlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.feature.add.data.repository.RoomRecurringExpenseRepository
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.PlaceSuggestionRepository
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.ReceiptTextReader
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Repositórios das sugestões de Local e dos gastos recorrentes, e o leitor de recibos. */
@Module
@InstallIn(SingletonComponent::class)
abstract class AddDataModule {

    @Binds
    abstract fun bindPlaceSuggestionRepository(
        impl: RoomPlaceSuggestionRepository,
    ): PlaceSuggestionRepository

    @Binds
    abstract fun bindRecurringExpenseRepository(
        impl: RoomRecurringExpenseRepository,
    ): RecurringExpenseRepository

    @Binds
    abstract fun bindReceiptTextReader(impl: MlKitReceiptTextReader): ReceiptTextReader

    /** A restauração do backup (no `:core:data`) pede a conferência dos recorrentes por aqui. */
    @Binds
    abstract fun bindRecurringExpensesTrigger(
        impl: RecurringExpenseScheduler,
    ): RecurringExpensesTrigger
}
