package com.bruthi.aleworld.meusgastos.feature.details.di

import com.bruthi.aleworld.meusgastos.feature.details.data.repository.RoomReimbursementRepository
import com.bruthi.aleworld.meusgastos.feature.details.domain.repository.ReimbursementRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Repositório dos ressarcimentos por pessoa ("A receber"). */
@Module
@InstallIn(SingletonComponent::class)
abstract class DetailsDataModule {

    @Binds
    abstract fun bindReimbursementRepository(impl: RoomReimbursementRepository): ReimbursementRepository
}
