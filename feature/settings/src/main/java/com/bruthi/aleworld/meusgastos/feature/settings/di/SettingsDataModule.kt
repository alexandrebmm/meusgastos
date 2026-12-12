package com.bruthi.aleworld.meusgastos.feature.settings.di

import com.bruthi.aleworld.meusgastos.feature.settings.data.backup.RoomBackupRepository
import com.bruthi.aleworld.meusgastos.feature.settings.domain.repository.BackupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Repositório do backup local (arquivo JSON). */
@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsDataModule {

    @Binds
    abstract fun bindBackupRepository(impl: RoomBackupRepository): BackupRepository
}
