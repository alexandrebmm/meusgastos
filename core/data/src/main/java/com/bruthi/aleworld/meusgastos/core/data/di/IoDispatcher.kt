package com.bruthi.aleworld.meusgastos.core.data.di

import javax.inject.Qualifier

/** Marca o [kotlinx.coroutines.CoroutineDispatcher] para rede e disco (Dispatchers.IO). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
