package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor
import com.bruthi.aleworld.meusgastos.core.model.toHexColor
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.color.CATEGORY_PALETTE_COLUMNS
import com.bruthi.aleworld.meusgastos.core.ui.color.CategoryPalette
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.component.ImeAwareAlertDialog
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.AddColoredItemDialogStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.CheckboxRowPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.CheckboxRowPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ColorPalettePreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ColorPalettePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ColorSwatchPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ColorSwatchPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ContentColorSelectorPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.presentation.dataprovider.ContentColorSelectorPreviewParameterProvider

/**
 * Popup de criação de um item de lista (ex.: "Nova Área" ou "Nova Forma", o [title]), de
 * cima para baixo:
 * - Nome;
 * - Cor de fundo: a paleta do Google Planilhas ([CategoryPalette], 80 cores) ou o código
 *   hexadecimal digitado em "Código do fundo" (os dois ficam sincronizados);
 * - Cor da letra: branca ou preta (de início, a que mais contrasta com o fundo);
 * - Nas Formas ([AddColoredItemDialogState.showsReimbursementOptions]): "Aceita
 *   ressarcimento" e "Esconde o campo de ressarcimento";
 * - Prévia da etiqueta, com o nome e as cores escolhidas.
 *
 * "Adicionar" só fica ativo com nome e fundo válidos, e vira "Salvando…" enquanto o item é
 * gravado na planilha.
 */
@Composable
internal fun AddColoredItemDialog(
    title: String,
    state: AddColoredItemDialogState,
    onNameChange: (String) -> Unit,
    onColorSelect: (Long) -> Unit,
    onHexChange: (String) -> Unit,
    onContentColorSelect: (Long) -> Unit,
    onAcceptsReimbursementChange: (Boolean) -> Unit,
    onHidesReimbursementChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Popup que fica acima do teclado (os campos Nome e Código abrem o teclado).
    ImeAwareAlertDialog(
        onDismissRequest = { if (!state.isSaving) onDismiss() },
        title = { Text(title) },
        text = {
            // Lidos aqui dentro: o popup é outra janela, com foco e teclado próprios.
            val focusManager = LocalFocusManager.current
            val keyboardController = LocalSoftwareKeyboardController.current
            val hideKeyboard = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.colored_item_name)) },
                    singleLine = true,
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { error -> { Text(error.asString()) } },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    // "Confirmar" do teclado só fecha o teclado: falta escolher as cores.
                    keyboardActions = hideKeyboard,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(text = stringResource(R.string.colored_item_background), style = MaterialTheme.typography.labelLarge)
                ColorPalette(
                    selected = state.backgroundColor,
                    onColorSelect = onColorSelect,
                )
                OutlinedTextField(
                    value = state.hexText,
                    onValueChange = onHexChange,
                    label = { Text(stringResource(R.string.colored_item_background_code)) },
                    placeholder = { Text("#3d85c6") },
                    singleLine = true,
                    isError = state.hexError != null,
                    supportingText = state.hexError?.let { error -> { Text(error.asString()) } },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = hideKeyboard,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(text = stringResource(R.string.colored_item_content_color), style = MaterialTheme.typography.labelLarge)
                ContentColorSelector(
                    selected = state.effectiveContentColor,
                    onSelect = onContentColorSelect,
                )

                if (state.showsReimbursementOptions) {
                    CheckboxRow(
                        label = stringResource(R.string.colored_item_accepts_reimbursement),
                        checked = state.acceptsReimbursement,
                        onCheckedChange = onAcceptsReimbursementChange,
                    )
                    CheckboxRow(
                        label = stringResource(R.string.colored_item_hides_reimbursement),
                        checked = state.hidesReimbursement,
                        onCheckedChange = onHidesReimbursementChange,
                    )
                }

                val background = state.backgroundColor
                val content = state.effectiveContentColor
                if (background != null && content != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(text = stringResource(R.string.colored_item_preview), style = MaterialTheme.typography.bodyMedium)
                        ColorTag(
                            label = state.name.trim().ifEmpty { title },
                            colors = FieldColors(Color(background), Color(content)),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            contentPadding = ColorTagDefaults.LargePadding,
                        )
                    }
                }
                state.errorMessage?.let { message ->
                    Text(
                        text = message.asString(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.canConfirm) {
                Text(stringResource(if (state.isSaving) R.string.saving else R.string.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) { Text(stringResource(R.string.action_cancel)) }
        },
        modifier = modifier,
    )
}

/**
 * Grade da paleta, em linhas de [CATEGORY_PALETTE_COLUMNS] cores como no Google Planilhas.
 * As bolinhas dividem a largura disponível, então a grade cabe em qualquer tela.
 */
@Composable
internal fun ColorPalette(
    selected: Long?,
    onColorSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(SWATCH_SPACING),
        modifier = modifier.fillMaxWidth(),
    ) {
        CategoryPalette.chunked(CATEGORY_PALETTE_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(SWATCH_SPACING)) {
                row.forEach { color ->
                    ColorSwatch(
                        color = color,
                        selected = color == selected,
                        onClick = { onColorSelect(color) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                    )
                }
            }
        }
    }
}

/**
 * Bolinha de cor da paleta. Todas têm um contorno fino (para o branco e os tons claros
 * aparecerem); a escolhida ganha contorno grosso e um ✓ na cor que contrasta com o fundo.
 */
@Composable
internal fun ColorSwatch(
    color: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val description = stringResource(R.string.colored_item_color, color.toHexColor())
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(Color(color))
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = description
            },
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color(contrastingContentColor(color)),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/** Escolha da cor da letra: "Branca" ou "Preta"; nada marcado enquanto não há fundo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ContentColorSelector(
    selected: Long?,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf(
        WHITE_CONTENT_COLOR to stringResource(R.string.content_color_white),
        BLACK_CONTENT_COLOR to stringResource(R.string.content_color_black),
    )
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (color, label) ->
            SegmentedButton(
                selected = color == selected,
                onClick = { onSelect(color) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(label)
            }
        }
    }
}

private val SWATCH_SPACING = 4.dp

/** Caixa de seleção com o texto ao lado; tocar na linha inteira marca ou desmarca. */
@Composable
internal fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun AddColoredItemDialogPreview(
    @PreviewParameter(AddColoredItemDialogStatePreviewParameterProvider::class)
    state: AddColoredItemDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        AddColoredItemDialog(
            title = stringResource(
                if (state.showsReimbursementOptions) R.string.payment_methods_add else R.string.categories_add,
            ),
            state = state,
            onNameChange = {},
            onColorSelect = {},
            onHexChange = {},
            onContentColorSelect = {},
            onAcceptsReimbursementChange = {},
            onHidesReimbursementChange = {},
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ColorPalettePreview(
    @PreviewParameter(ColorPalettePreviewParameterProvider::class) data: ColorPalettePreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColorPalette(selected = data.selected, onColorSelect = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ColorSwatchPreview(
    @PreviewParameter(ColorSwatchPreviewParameterProvider::class) data: ColorSwatchPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColorSwatch(
            color = data.color,
            selected = data.selected,
            onClick = {},
            modifier = Modifier.size(36.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentColorSelectorPreview(
    @PreviewParameter(ContentColorSelectorPreviewParameterProvider::class)
    data: ContentColorSelectorPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ContentColorSelector(selected = data.selected, onSelect = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun CheckboxRowPreview(
    @PreviewParameter(CheckboxRowPreviewParameterProvider::class) data: CheckboxRowPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        CheckboxRow(label = data.label, checked = data.checked, onCheckedChange = {})
    }
}

// endregion
