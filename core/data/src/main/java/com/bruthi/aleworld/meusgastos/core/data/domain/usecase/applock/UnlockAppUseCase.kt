package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock

import com.bruthi.aleworld.meusgastos.core.data.security.AppLock
import javax.inject.Inject

/** Desbloqueia "Listar" e "Detalhes" até o app sair da tela. */
class UnlockAppUseCase @Inject constructor(
    private val appLock: AppLock,
) {
    operator fun invoke() = appLock.unlock()
}
