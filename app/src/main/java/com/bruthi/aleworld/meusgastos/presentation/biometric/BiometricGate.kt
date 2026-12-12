package com.bruthi.aleworld.meusgastos.presentation.biometric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.withResumed
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.biometric.BiometricAuthenticator
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.core.ui.theme.dataprovider.DarkThemePreviewParameterProvider

/**
 * Protege [content] com a biometria ("Listar" e "Detalhes"). Com a opção "Biometria" das
 * Configurações ligada, mostra a tela de bloqueio até o usuário se identificar; o pedido
 * abre sozinho assim que a tela fica visível, e o botão "Desbloquear" o abre de novo
 * depois de um cancelamento. O desbloqueio vale para as duas telas até o app sair da tela.
 *
 * Se o celular não tiver biometria nem bloqueio de tela configurado (ex.: o usuário tirou
 * o bloqueio depois de ligar a opção), não há como pedir a identificação, e o conteúdo é
 * exibido normalmente.
 */
@Composable
fun BiometricGate(
    content: @Composable () -> Unit,
    viewModel: BiometricGateViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    when (state) {
        BiometricGateState.LOADING -> Box(modifier = Modifier.fillMaxSize())
        BiometricGateState.UNLOCKED -> content()
        BiometricGateState.LOCKED -> if (!BiometricAuthenticator.isAvailable(context)) {
            content()
        } else {
            val title = stringResource(R.string.biometric_prompt_title)
            val subtitle = stringResource(R.string.biometric_prompt_subtitle)
            val authenticate = {
                BiometricAuthenticator.authenticate(
                    context = context,
                    title = title,
                    subtitle = subtitle,
                    onSuccess = viewModel::onUnlocked,
                )
            }
            // Só pede com a tela visível: o bloqueio também acontece com o app em segundo
            // plano, e aí o pedido espera ele voltar.
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            LaunchedEffect(Unit) { lifecycle.withResumed { authenticate() } }

            LockedContent(onUnlockClick = authenticate)
        }
    }
}

/** Tela de bloqueio: cadeado, explicação e o botão "Desbloquear". */
@Composable
internal fun LockedContent(
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(R.string.biometric_locked_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.biometric_locked_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onUnlockClick) { Text(stringResource(R.string.biometric_unlock)) }
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun LockedContentPreview(
    @PreviewParameter(DarkThemePreviewParameterProvider::class) darkTheme: Boolean,
) {
    MeusGastosTheme(darkTheme = darkTheme, dynamicColor = false) {
        LockedContent(onUnlockClick = {})
    }
}

// endregion
