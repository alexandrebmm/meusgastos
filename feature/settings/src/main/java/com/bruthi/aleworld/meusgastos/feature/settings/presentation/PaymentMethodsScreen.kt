package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Tela "Formas", aberta pelas Configurações: a lista das Formas, arrastar para remover
 * (com confirmação) e o botão "Nova Forma". [onBack] volta para as Configurações.
 */
@Composable
fun PaymentMethodsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PaymentMethodsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ColoredListContent(
        kind = ColoredListKind.PAYMENT_METHODS,
        uiState = uiState,
        actions = viewModel.actions,
        onBack = onBack,
        modifier = modifier,
    )
}

// region Preview

// PaymentMethodsScreen não tem preview: depende do ViewModel do Hilt. O conteúdo
// (ColoredListContent) tem preview no próprio arquivo, inclusive com as Formas.

// endregion
