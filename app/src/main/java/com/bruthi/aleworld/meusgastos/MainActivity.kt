package com.bruthi.aleworld.meusgastos

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.applock.LockAppUseCase
import com.bruthi.aleworld.meusgastos.core.data.domain.usecase.preferences.ObserveThemeModeUseCase
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringPrefillRequests
import com.bruthi.aleworld.meusgastos.feature.add.domain.usecase.RequestRecurringPrefillUseCase
import com.bruthi.aleworld.meusgastos.presentation.navigation.MeusGastosRoot
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Única Activity do app: toda a navegação acontece em Compose (Navigation 3). É uma
 * FragmentActivity porque o pedido de biometria (BiometricPrompt) precisa dela.
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var observeThemeMode: ObserveThemeModeUseCase

    @Inject
    lateinit var lockApp: LockAppUseCase

    @Inject
    lateinit var requestRecurringPrefill: RequestRecurringPrefillUseCase

    // Aumenta a cada toque numa notificação de lembrete: a navegação abre "Adicionar".
    private var openAddRequests by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        // O app desenha atrás das barras do sistema; cada tela cuida dos próprios espaços.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Ao recriar a Activity (ex.: girar), o Intent já foi tratado.
        if (savedInstanceState == null) handleLaunchIntent(intent)
        setContent {
            // O tema escolhido em Configurações é aplicado assim que muda.
            val themeMode by observeThemeMode()
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            // Ícones da barra de status e de navegação (relógio, bateria...) sempre legíveis:
            // claros no tema escuro e escuros no tema claro, de acordo com o tema do APP
            // (que pode ser diferente do tema do sistema).
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = LightNavigationScrim,
                        darkScrim = DarkNavigationScrim,
                    ) { darkTheme },
                )
                onDispose {}
            }

            MeusGastosTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MeusGastosRoot(openAddRequests = openAddRequests)
                }
            }
        }
    }

    /** Toque na notificação, no atalho ou no widget com o app já aberto. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    /**
     * Atalho do ícone ou widget "Novo gasto" ([ACTION_ADD_EXPENSE]): abre a aba
     * "Adicionar", de onde estiver. Notificação de lembrete: ver [handleRecurringReminder].
     */
    private fun handleLaunchIntent(intent: Intent?) {
        if (intent != null && intent.action == ACTION_ADD_EXPENSE) {
            // Tratado: girar o celular depois não abre "Adicionar" de novo.
            intent.action = Intent.ACTION_MAIN
            openAddRequests++
            return
        }
        handleRecurringReminder(intent)
    }

    /**
     * Notificação de lembrete de um gasto recorrente: pede para "Adicionar" vir preenchida
     * com ele e abre essa aba.
     */
    private fun handleRecurringReminder(intent: Intent?) {
        val id = intent?.getLongExtra(RecurringPrefillRequests.EXTRA_RECURRING_EXPENSE_ID, 0L) ?: 0L
        if (id <= 0L) return
        intent?.removeExtra(RecurringPrefillRequests.EXTRA_RECURRING_EXPENSE_ID)
        requestRecurringPrefill(id)
        openAddRequests++
    }

    /**
     * O app saiu da tela (Home, outro app, tela apagada): "Listar" e "Detalhes" voltam a
     * pedir a biometria. Girar o celular também passa por aqui, mas não bloqueia.
     */
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) lockApp()
    }

    companion object {
        /**
         * Abre o app direto em "Adicionar" (atalho do ícone e widget). O mesmo texto está em
         * res/xml/shortcuts.xml.
         */
        const val ACTION_ADD_EXPENSE = "com.bruthi.aleworld.meusgastos.action.ADD_EXPENSE"
    }
}

/** Véu da barra de navegação por botões (o mesmo padrão do androidx.activity). */
private val LightNavigationScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DarkNavigationScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
