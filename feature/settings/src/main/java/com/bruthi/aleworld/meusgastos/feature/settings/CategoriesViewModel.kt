package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruthi.aleworld.meusgastos.core.data.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Tela "Áreas": a lista das Áreas, a remoção (arrastar + confirmar) e o popup "Nova
 * Área". Adicionar e remover gravam primeiro na planilha (aba Configurações, colunas C a
 * E), por isso precisam de internet.
 */
@HiltViewModel
class CategoriesViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val editor = ColoredListEditor(
        scope = viewModelScope,
        itemLabel = "Área",
        showsReimbursementOptions = false,
        currentNames = { uiState.value.items.map { it.name } },
        add = { state ->
            categoryRepository.addCategory(
                name = state.name.trim(),
                backgroundColor = state.backgroundColor ?: 0L,
                contentColor = state.effectiveContentColor ?: 0L,
            )
        },
        remove = categoryRepository::removeCategory,
        isFullScreen = true,
    )

    /** Ações da tela. */
    val actions: ColoredListActions get() = editor.actions

    val uiState: StateFlow<ColoredListUiState> = combine(
        categoryRepository.observeCategories(),
        editor.dialogs,
    ) { categories, (listState, addDialog) ->
        ColoredListUiState(
            items = categories.map { it.toColoredItem() },
            listState = listState ?: ColoredItemsDialogState(),
            addDialog = addDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ColoredListUiState(),
    )
}
