package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Tela "Áreas", aberta pelas Configurações: a lista das Áreas, arrastar para remover (com
 * confirmação) e o botão "Nova Área". [onBack] volta para as Configurações.
 */
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ColoredListContent(
        kind = ColoredListKind.CATEGORIES,
        uiState = uiState,
        actions = viewModel.actions,
        onBack = onBack,
        modifier = modifier,
    )
}

// region Preview

// CategoriesScreen não tem preview: depende do ViewModel do Hilt. O conteúdo
// (ColoredListContent) tem preview no próprio arquivo.

// endregion
