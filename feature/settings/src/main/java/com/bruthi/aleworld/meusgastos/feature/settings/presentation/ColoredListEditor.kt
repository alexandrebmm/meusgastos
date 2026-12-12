package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ConfigListChangeResult
import com.bruthi.aleworld.meusgastos.core.model.parseHexColor
import com.bruthi.aleworld.meusgastos.core.model.toHexColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado e ações de uma lista editável das Configurações (Áreas ou Formas): a lista (num
 * popup com a lixeira ou numa tela cheia com o gesto de arrastar e a confirmação) e o
 * popup de criação, que abre por cima dela. Quem grava de fato é [add] e [remove] (os
 * repositórios); aqui fica só o estado da tela.
 *
 * @param itemLabel "Área" ou "Forma", para as mensagens.
 * @param showsReimbursementOptions true nas Formas (regras de ressarcimento no popup).
 * @param currentNames nomes atuais da lista, para avisar de nome repetido.
 * @param isFullScreen true na tela cheia: a lista já começa aberta e nunca fecha.
 */
internal class ColoredListEditor(
    private val scope: CoroutineScope,
    private val itemLabel: String,
    private val showsReimbursementOptions: Boolean,
    private val currentNames: () -> List<String>,
    private val add: suspend (AddColoredItemDialogState) -> ConfigListChangeResult,
    private val remove: suspend (String) -> ConfigListChangeResult,
    private val isFullScreen: Boolean = false,
) {
    private val listDialog =
        MutableStateFlow(if (isFullScreen) ColoredItemsDialogState() else null)
    private val addDialog = MutableStateFlow<AddColoredItemDialogState?>(null)

    /** Os dois popups juntos (null = fechado). */
    val dialogs: Flow<Pair<ColoredItemsDialogState?, AddColoredItemDialogState?>> =
        combine(listDialog, addDialog, ::Pair)

    val actions = ColoredListActions(
        onEditClick = ::onEditClick,
        onDismiss = ::onDismiss,
        onRemove = ::onRemove,
        onRemoveRequest = ::onRemoveRequest,
        onRemoveCancel = ::onRemoveCancel,
        onRemoveConfirm = ::onRemoveConfirm,
        onMessageShown = ::onMessageShown,
        onAddClick = ::onAddClick,
        onAddNameChange = ::onAddNameChange,
        onAddColorSelect = ::onAddColorSelect,
        onAddHexChange = ::onAddHexChange,
        onAddContentColorSelect = ::onAddContentColorSelect,
        onAddAcceptsReimbursementChange = ::onAddAcceptsReimbursementChange,
        onAddHidesReimbursementChange = ::onAddHidesReimbursementChange,
        onAddDismiss = ::onAddDismiss,
        onAddConfirm = ::onAddConfirm,
    )

    private fun onEditClick() {
        listDialog.value = ColoredItemsDialogState()
    }

    /** Não fecha enquanto um item está sendo removido (nem nunca, na tela cheia). */
    private fun onDismiss() {
        if (isFullScreen || listDialog.value?.isRemoving == true) return
        listDialog.value = null
    }

    /** Item arrastado na tela cheia: pede a confirmação antes de remover. */
    private fun onRemoveRequest(name: String) {
        val state = listDialog.value ?: return
        if (state.isRemoving) return
        listDialog.value = state.copy(pendingRemovalName = name, errorMessage = null)
    }

    private fun onRemoveCancel() {
        listDialog.update { it?.copy(pendingRemovalName = null) }
    }

    /** "Remover" no popup de confirmação. */
    private fun onRemoveConfirm() {
        val name = listDialog.value?.pendingRemovalName ?: return
        listDialog.update { it?.copy(pendingRemovalName = null) }
        onRemove(name)
    }

    /** A tela cheia já exibiu o erro (snackbar). */
    private fun onMessageShown() {
        listDialog.update { it?.copy(errorMessage = null) }
    }

    /**
     * Remove o item na planilha e no celular. Se houver gastos com ele (no celular ou na
     * planilha), não remove e explica o motivo no popup.
     */
    private fun onRemove(name: String) {
        val state = listDialog.value ?: return
        if (state.isRemoving) return
        listDialog.value = state.copy(removingName = name, errorMessage = null)
        scope.launch {
            val errorMessage = when (val result = remove(name)) {
                ConfigListChangeResult.Success -> null
                is ConfigListChangeResult.InUse -> inUseMessage(result.names.ifEmpty { listOf(name) })
                is ConfigListChangeResult.Failure -> result.message
            }
            listDialog.update { it?.copy(removingName = null, errorMessage = errorMessage) }
        }
    }

    /** Abre o popup de criação, já sabendo quais nomes estão em uso. */
    private fun onAddClick() {
        listDialog.update { it?.copy(errorMessage = null) }
        addDialog.value = AddColoredItemDialogState(
            existingNames = currentNames().map { it.lowercase() }.toSet(),
            showsReimbursementOptions = showsReimbursementOptions,
        )
    }

    private fun onAddNameChange(name: String) {
        addDialog.update { it?.copy(name = name, errorMessage = null) }
    }

    /** Cor tocada na paleta: vira o fundo e preenche o "Código do fundo". */
    private fun onAddColorSelect(color: Long) {
        addDialog.update {
            it?.copy(backgroundColor = color, hexText = color.toHexColor(), errorMessage = null)
        }
    }

    /** Código digitado: o fundo só muda quando o código é válido ("#rrggbb"). */
    private fun onAddHexChange(text: String) {
        val trimmed = text.trim().take(MAX_HEX_LENGTH)
        addDialog.update {
            it?.copy(hexText = trimmed, backgroundColor = parseHexColor(trimmed), errorMessage = null)
        }
    }

    /** Cor da letra escolhida (branca ou preta); passa a valer no lugar da automática. */
    private fun onAddContentColorSelect(color: Long) {
        addDialog.update { it?.copy(contentColor = color, errorMessage = null) }
    }

    private fun onAddAcceptsReimbursementChange(accepts: Boolean) {
        addDialog.update { it?.copy(acceptsReimbursement = accepts, errorMessage = null) }
    }

    private fun onAddHidesReimbursementChange(hides: Boolean) {
        addDialog.update { it?.copy(hidesReimbursement = hides, errorMessage = null) }
    }

    /** Não fecha enquanto o item está sendo gravado. */
    private fun onAddDismiss() {
        if (addDialog.value?.isSaving == true) return
        addDialog.value = null
    }

    /** Grava o novo item na planilha e no celular; só fecha o popup se der certo. */
    private fun onAddConfirm() {
        val state = addDialog.value ?: return
        if (!state.canConfirm || state.effectiveContentColor == null) return
        addDialog.update { it?.copy(isSaving = true, errorMessage = null) }
        scope.launch {
            when (val result = add(state)) {
                ConfigListChangeResult.Success -> addDialog.value = null
                is ConfigListChangeResult.InUse -> addDialog.update {
                    it?.copy(isSaving = false, errorMessage = inUseMessage(result.names))
                }
                is ConfigListChangeResult.Failure -> addDialog.update {
                    it?.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    private fun inUseMessage(names: List<String>): String =
        if (names.size == 1) {
            "Não dá para remover: há gastos com a $itemLabel ${names.single()}."
        } else {
            "Não dá para remover: há gastos com as ${itemLabel}s ${names.joinToString(", ")}."
        }
}

/** Ações de uma lista editável, repassadas pela tela (Configurações ou a tela cheia). */
class ColoredListActions(
    val onEditClick: () -> Unit,
    val onDismiss: () -> Unit,
    val onRemove: (String) -> Unit,
    val onRemoveRequest: (String) -> Unit,
    val onRemoveCancel: () -> Unit,
    val onRemoveConfirm: () -> Unit,
    val onMessageShown: () -> Unit,
    val onAddClick: () -> Unit,
    val onAddNameChange: (String) -> Unit,
    val onAddColorSelect: (Long) -> Unit,
    val onAddHexChange: (String) -> Unit,
    val onAddContentColorSelect: (Long) -> Unit,
    val onAddAcceptsReimbursementChange: (Boolean) -> Unit,
    val onAddHidesReimbursementChange: (Boolean) -> Unit,
    val onAddDismiss: () -> Unit,
    val onAddConfirm: () -> Unit,
) {
    companion object {
        /** Ações que não fazem nada (previews). */
        val None = ColoredListActions(
            onEditClick = {},
            onDismiss = {},
            onRemove = {},
            onRemoveRequest = {},
            onRemoveCancel = {},
            onRemoveConfirm = {},
            onMessageShown = {},
            onAddClick = {},
            onAddNameChange = {},
            onAddColorSelect = {},
            onAddHexChange = {},
            onAddContentColorSelect = {},
            onAddAcceptsReimbursementChange = {},
            onAddHidesReimbursementChange = {},
            onAddDismiss = {},
            onAddConfirm = {},
        )
    }
}

/** Tamanho máximo do código do fundo: "#" e seis dígitos. */
private const val MAX_HEX_LENGTH = 7
