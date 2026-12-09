package com.bruthi.aleworld.meusgastos.core.ui.biometric

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Pede a biometria do celular (digital ou rosto) e aceita também o bloqueio de tela (PIN,
 * padrão ou senha), para funcionar em qualquer aparelho com bloqueio configurado.
 */
object BiometricAuthenticator {

    /** Biometria ou bloqueio de tela: a combinação aceita do Android 8 em diante. */
    private const val AUTHENTICATORS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

    /** true se o celular tem biometria ou bloqueio de tela configurado. */
    fun isAvailable(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(AUTHENTICATORS) ==
            BiometricManager.BIOMETRIC_SUCCESS

    /**
     * Abre o pedido de biometria. [onSuccess] só é chamado se o usuário se identificar;
     * [onFailure], se ele cancelar ou se der erro (ex.: muitas tentativas).
     */
    fun authenticate(
        context: Context,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailure: () -> Unit = {},
    ) {
        val activity = context.findFragmentActivity() ?: return onFailure()
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                // Digital não reconhecida não cai aqui: o próprio pedido deixa tentar de novo.
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onFailure()
                }
            },
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()
        prompt.authenticate(promptInfo)
    }

    /** A Activity por trás do contexto do Compose (que pode vir embrulhado). */
    private fun Context.findFragmentActivity(): FragmentActivity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is FragmentActivity) return current
            current = current.baseContext
        }
        return null
    }
}
