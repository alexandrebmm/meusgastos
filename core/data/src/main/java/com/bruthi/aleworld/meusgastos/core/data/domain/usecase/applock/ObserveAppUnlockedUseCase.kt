package com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock

import com.bruthi.aleworld.meusgastos.core.data.security.AppLock
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** Se "Listar" e "Detalhes" já foram desbloqueadas pela biometria nesta sessão. */
class ObserveAppUnlockedUseCase @Inject constructor(
    private val appLock: AppLock,
) {
    operator fun invoke(): StateFlow<Boolean> = appLock.isUnlocked
}
