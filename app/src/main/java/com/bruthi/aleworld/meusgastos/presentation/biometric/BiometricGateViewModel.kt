package com.bruthi.aleworld.meusgastos.presentation.biometric

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock.ObserveAppUnlockedUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock.UnlockAppUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveRequireBiometricsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Situação de uma tela protegida pela biometria. */
enum class BiometricGateState {
    /** Ainda lendo a preferência: nada é exibido, para o conteúdo não piscar. */
    LOADING,

    /** Biometria desligada nas Configurações ou já desbloqueada nesta sessão. */
    UNLOCKED,

    /** Biometria ligada e ainda não desbloqueada. */
    LOCKED,
}

@HiltViewModel
class BiometricGateViewModel @Inject constructor(
    observeRequireBiometrics: ObserveRequireBiometricsUseCase,
    observeAppUnlocked: ObserveAppUnlockedUseCase,
    private val unlockApp: UnlockAppUseCase,
) : ViewModel() {

    val state: StateFlow<BiometricGateState> = combine(
        observeRequireBiometrics(),
        observeAppUnlocked(),
    ) { required, unlocked ->
        if (required && !unlocked) BiometricGateState.LOCKED else BiometricGateState.UNLOCKED
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BiometricGateState.LOADING,
    )

    /** Biometria confirmada: libera "Listar" e "Detalhes" até o app sair da tela. */
    fun onUnlocked() {
        unlockApp()
    }
}
