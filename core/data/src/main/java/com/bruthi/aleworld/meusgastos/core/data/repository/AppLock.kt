package com.bruthi.aleworld.meusgastos.core.data.repository

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Se as telas protegidas pela biometria ("Listar" e "Detalhes") já foram desbloqueadas
 * nesta sessão. Fica só na memória: começa bloqueado a cada vez que o app abre e volta a
 * bloquear quando o app sai da tela (ver a MainActivity). Um desbloqueio vale para as duas
 * telas.
 */
@Singleton
class AppLock @Inject constructor() {

    private val unlocked = MutableStateFlow(false)

    val isUnlocked: StateFlow<Boolean> = unlocked.asStateFlow()

    fun unlock() {
        unlocked.value = true
    }

    fun lock() {
        unlocked.value = false
    }
}
