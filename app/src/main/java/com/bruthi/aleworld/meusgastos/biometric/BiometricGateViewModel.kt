package com.bruthi.aleworld.meusgastos.biometric

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.UserPreferencesRepository
import com.bruthi.aleworld.meusgastos.core.data.security.AppLock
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
    userPreferencesRepository: UserPreferencesRepository,
    private val appLock: AppLock,
) : ViewModel() {

    val state: StateFlow<BiometricGateState> = combine(
        userPreferencesRepository.requireBiometrics,
        appLock.isUnlocked,
    ) { required, unlocked ->
        if (required && !unlocked) BiometricGateState.LOCKED else BiometricGateState.UNLOCKED
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BiometricGateState.LOADING,
    )

    /** Biometria confirmada: libera "Listar" e "Detalhes" até o app sair da tela. */
    fun onUnlocked() {
        appLock.unlock()
    }
}
