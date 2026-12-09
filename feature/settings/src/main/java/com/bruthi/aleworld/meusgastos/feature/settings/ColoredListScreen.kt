package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColoredListUiStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.RemoveItemConfirmationDialogPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.RemoveItemConfirmationDialogPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.SwipeToRemoveItemRowPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.SwipeToRemoveItemRowPreviewParameterProvider

/**
 * Tela cheia de uma lista editável (ex.: "Áreas"): a barra superior com o botão de voltar,
 * a explicação, os itens com a etiqueta colorida e o botão [addLabel] (ex.: "Nova Área"),
 * que abre o popup de criação.
 *
 * Arrastar um item para a esquerda pede a confirmação; só depois dela o item é removido
 * (na planilha e no celular). Enquanto isso, a linha mostra um indicador de progresso.
 * Erros (ex.: item com gastos, sem internet) aparecem numa snackbar.
 *
 * @param itemLabel "Área" ou "Forma", para o popup de confirmação.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ColoredListContent(
    title: String,
    description: String,
    itemLabel: String,
    addLabel: String,
    uiState: ColoredListUiState,
    actions: ColoredListActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = uiState.listState
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(listState.errorMessage) {
        listState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            actions.onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = actions.onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(addLabel) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { paddingValues ->
        LazyColumn(
            // Espaço no fim para o último item não ficar embaixo do botão flutuante.
            contentPadding = PaddingValues(bottom = 88.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            item {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                HorizontalDivider()
            }
            items(uiState.items, key = { it.name }) { item ->
                SwipeToRemoveItemRow(
                    item = item,
                    isPendingRemoval = listState.pendingRemovalName == item.name,
                    isRemoving = listState.removingName == item.name,
                    removeEnabled = !listState.isRemoving,
                    onRemoveRequest = { actions.onRemoveRequest(item.name) },
                )
                HorizontalDivider()
            }
        }
    }

    listState.pendingRemovalName?.let { name ->
        RemoveItemConfirmationDialog(
            itemLabel = itemLabel,
            name = name,
            onConfirm = actions.onRemoveConfirm,
            onDismiss = actions.onRemoveCancel,
        )
    }

    uiState.addDialog?.let { state ->
        AddColoredItemDialog(
            title = addLabel,
            state = state,
            onNameChange = actions.onAddNameChange,
            onColorSelect = actions.onAddColorSelect,
            onHexChange = actions.onAddHexChange,
            onContentColorSelect = actions.onAddContentColorSelect,
            onAcceptsReimbursementChange = actions.onAddAcceptsReimbursementChange,
            onHidesReimbursementChange = actions.onAddHidesReimbursementChange,
            onConfirm = actions.onAddConfirm,
            onDismiss = actions.onAddDismiss,
        )
    }
}

/**
 * Uma linha da tela cheia: a etiqueta colorida do item. Arrastar para a esquerda revela o
 * fundo vermelho com a lixeira e chama [onRemoveRequest]; a remoção só acontece depois da
 * confirmação. Com [isRemoving], mostra o progresso à direita; sem [removeEnabled] (outro
 * item sendo removido), o gesto fica desligado.
 *
 * [isPendingRemoval] é true enquanto a confirmação deste item está aberta. O estado do
 * gesto é recriado (já na posição inicial, sem animação) sempre que esse valor muda: ao
 * abrir a confirmação, a linha volta para o lugar; ao cancelar, continua no lugar, sem
 * sobrar lixeira nem fundo vermelho. Isso não depende de animar a volta do gesto, que
 * podia ficar pela metade.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeToRemoveItemRow(
    item: ColoredItem,
    isPendingRemoval: Boolean,
    isRemoving: Boolean,
    removeEnabled: Boolean,
    onRemoveRequest: () -> Unit,
    modifier: Modifier = Modifier,
) = key(isPendingRemoval) {
    val swipeState = rememberSwipeToDismissBoxState()
    LaunchedEffect(swipeState.currentValue) {
        if (swipeState.currentValue == SwipeToDismissBoxValue.EndToStart && !isPendingRemoval) {
            onRemoveRequest()
        }
    }

    SwipeToDismissBox(
        state = swipeState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = removeEnabled && !isRemoving,
        backgroundContent = {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Remover ${item.name}",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                // Fundo opaco: sem ele, o vermelho apareceria por trás da linha parada.
                .background(MaterialTheme.colorScheme.surface)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            ColorTag(
                label = item.name,
                colors = FieldColors(Color(item.backgroundColor), Color(item.contentColor)),
                textStyle = MaterialTheme.typography.bodyLarge,
                contentPadding = ColorTagDefaults.LargePadding,
            )
            if (isRemoving) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }
    }
}

/** Confirmação depois de arrastar um item: "Remover a Área Lazer?". */
@Composable
internal fun RemoveItemConfirmationDialog(
    itemLabel: String,
    name: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Remover a $itemLabel $name?") },
        text = {
            Text(
                "A $itemLabel será removida da planilha (aba Configurações) e do celular. " +
                    "Se houver gastos com ela, a remoção não é feita.",
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Remover", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ColoredListContentPreview(
    @PreviewParameter(ColoredListUiStatePreviewParameterProvider::class) uiState: ColoredListUiState,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredListContent(
            title = "Áreas",
            description = CATEGORIES_DESCRIPTION,
            itemLabel = "Área",
            addLabel = "Nova Área",
            uiState = uiState,
            actions = ColoredListActions.None,
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SwipeToRemoveItemRowPreview(
    @PreviewParameter(SwipeToRemoveItemRowPreviewParameterProvider::class) data: SwipeToRemoveItemRowPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        SwipeToRemoveItemRow(
            item = data.item,
            isPendingRemoval = false,
            isRemoving = data.isRemoving,
            removeEnabled = data.removeEnabled,
            onRemoveRequest = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RemoveItemConfirmationDialogPreview(
    @PreviewParameter(RemoveItemConfirmationDialogPreviewParameterProvider::class)
    data: RemoveItemConfirmationDialogPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        RemoveItemConfirmationDialog(
            itemLabel = data.itemLabel,
            name = data.name,
            onConfirm = {},
            onDismiss = {},
        )
    }
}

// endregion
