package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock

import com.bruthi.aleworld.meusgastos.core.data.security.AppLock
import javax.inject.Inject

/** Volta a bloquear "Listar" e "Detalhes" (o app saiu da tela). */
class LockAppUseCase @Inject constructor(
    private val appLock: AppLock,
) {
    operator fun invoke() = appLock.lock()
}
