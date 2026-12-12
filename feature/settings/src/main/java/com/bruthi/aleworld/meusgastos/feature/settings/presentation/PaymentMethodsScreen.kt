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
        title = "Formas",
        description = PAYMENT_METHODS_DESCRIPTION,
        itemLabel = "Forma",
        addLabel = "Nova Forma",
        uiState = uiState,
        actions = viewModel.actions,
        onBack = onBack,
        modifier = modifier,
    )
}

/** Texto do topo da tela "Formas". */
internal const val PAYMENT_METHODS_DESCRIPTION =
    "As Formas ficam na aba Configurações da planilha; adicionar e remover precisam de " +
        "internet. Arraste uma Forma para a esquerda para removê-la. Formas usadas em " +
        "gastos não podem ser removidas."

// region Preview

// PaymentMethodsScreen não tem preview: depende do ViewModel do Hilt. O conteúdo
// (ColoredListContent) tem preview no próprio arquivo, inclusive com as Formas.

// endregion
