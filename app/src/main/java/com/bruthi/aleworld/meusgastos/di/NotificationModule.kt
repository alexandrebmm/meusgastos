package com.bruthi.aleworld.meusgastos.di

import com.bruthi.aleworld.meusgastos.core.data.domain.service.SyncProblemNotifier
import com.bruthi.aleworld.meusgastos.notification.AndroidSyncProblemNotifier
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Notificações que dependem do `:app` (ícone e tela a abrir). */
@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    abstract fun bindSyncProblemNotifier(impl: AndroidSyncProblemNotifier): SyncProblemNotifier
}
