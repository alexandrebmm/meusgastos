package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ColoredListContentPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ColoredListContentPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.RemoveItemConfirmationDialogPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.RemoveItemConfirmationDialogPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.SwipeToRemoveItemRowPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.SwipeToRemoveItemRowPreviewParameterProvider
import kotlin.math.roundToInt

/**
 * Tela cheia de uma lista editável ("Áreas" ou "Formas"): a barra superior com o botão de voltar,
 * a explicação, os itens com a etiqueta colorida e o botão de adicionar (ex.: "Nova Área"),
 * que abre o popup de criação.
 *
 * Arrastar um item para a esquerda pede a confirmação; só depois dela o item é removido
 * (na planilha e no celular). Enquanto isso, a linha mostra um indicador de progresso.
 * Erros (ex.: item com gastos, sem internet) aparecem numa snackbar.
 *
 * @param kind Áreas ou Formas: decide o título, a explicação e os textos dos popups.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ColoredListContent(
    kind: ColoredListKind,
    uiState: ColoredListUiState,
    actions: ColoredListActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = uiState.listState
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(listState.errorMessage) {
        listState.errorMessage?.let {
            snackbarHostState.showSnackbar(it.asString(context))
            actions.onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(kind.titleRes)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = actions.onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(kind.addLabelRes)) },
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
                    text = stringResource(kind.descriptionRes),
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
            kind = kind,
            name = name,
            onConfirm = actions.onRemoveConfirm,
            onDismiss = actions.onRemoveCancel,
        )
    }

    uiState.addDialog?.let { state ->
        AddColoredItemDialog(
            title = stringResource(kind.addLabelRes),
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
 * Uma linha da tela cheia: a etiqueta colorida do item, que pode ser arrastada para a
 * esquerda até no máximo [REMOVE_ACTION_WIDTH], revelando à direita a lixeira (centralizada
 * nesse espaço, com fundo vermelho).
 *
 * Soltando depois da metade do caminho, a linha fica aberta e chama [onRemoveRequest]
 * (abre a confirmação); antes disso, volta para o lugar. Com a linha aberta, tocar na
 * lixeira também pede a confirmação.
 *
 * [isPendingRemoval] é true enquanto a confirmação deste item está aberta: a linha fica
 * aberta até ela fechar. Ao fechar (Cancelar, ou Remover, quando o progresso aparece), a
 * linha volta para o lugar na hora, sem animação, como se não tivesse sido arrastada.
 *
 * Com [isRemoving], mostra o progresso à direita; sem [removeEnabled] (outro item sendo
 * removido), o gesto fica desligado.
 */
@Composable
internal fun SwipeToRemoveItemRow(
    item: ColoredItem,
    isPendingRemoval: Boolean,
    isRemoving: Boolean,
    removeEnabled: Boolean,
    onRemoveRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxOffsetPx = with(LocalDensity.current) { REMOVE_ACTION_WIDTH.toPx() }
    // Deslocamento da linha: 0 parada, -maxOffsetPx toda aberta.
    var offsetX by remember { mutableFloatStateOf(0f) }
    val dragEnabled = removeEnabled && !isRemoving && !isPendingRemoval

    // Confirmação fechada (ou nunca aberta): a linha volta para o lugar na hora.
    LaunchedEffect(isPendingRemoval) {
        if (!isPendingRemoval) offsetX = 0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        // Fundo: só o espaço que a linha revela, com a lixeira no centro dele.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(REMOVE_ACTION_WIDTH)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.errorContainer)
                .clickable(enabled = dragEnabled && offsetX != 0f, onClick = onRemoveRequest),
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = stringResource(R.string.remove_item, item.name),
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = dragEnabled,
                    state = rememberDraggableState { delta ->
                        offsetX = (offsetX + delta).coerceIn(-maxOffsetPx, 0f)
                    },
                    onDragStopped = {
                        val opened = offsetX <= -maxOffsetPx / 2
                        animate(
                            initialValue = offsetX,
                            targetValue = if (opened) -maxOffsetPx else 0f,
                        ) { value, _ -> offsetX = value }
                        if (opened) onRemoveRequest()
                    },
                )
                // Fundo opaco: a lixeira só aparece no espaço que a linha deixa livre.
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

/** Largura máxima do arrasto: o espaço em que a lixeira aparece, centralizada. */
private val REMOVE_ACTION_WIDTH = 72.dp

/** Confirmação depois de arrastar um item: "Remover a Área Lazer?". */
@Composable
internal fun RemoveItemConfirmationDialog(
    kind: ColoredListKind,
    name: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(kind.removeTitleRes, name)) },
        text = {
            Text(stringResource(kind.removeMessageRes))
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
        modifier = modifier,
    )
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ColoredListContentPreview(
    @PreviewParameter(ColoredListContentPreviewParameterProvider::class) data: ColoredListContentPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColoredListContent(
            kind = data.kind,
            uiState = data.uiState,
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
            kind = data.kind,
            name = data.name,
            onConfirm = {},
            onDismiss = {},
        )
    }
}

// endregion
