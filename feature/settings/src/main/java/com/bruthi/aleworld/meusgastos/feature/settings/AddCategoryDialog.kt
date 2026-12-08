package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory
import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor
import com.bruthi.aleworld.meusgastos.core.model.toHexColor
import com.bruthi.aleworld.meusgastos.core.ui.color.CategoryPalette
import com.bruthi.aleworld.meusgastos.core.ui.component.CategoryTag
import com.bruthi.aleworld.meusgastos.core.ui.component.ColorTagDefaults
import com.bruthi.aleworld.meusgastos.core.ui.component.ImeAwareAlertDialog
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.AddCategoryDialogStatePreviewParameterProvider
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColorSwatchPreviewData
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ColorSwatchPreviewParameterProvider

/**
 * Popup "Nova Área": nome, cor de fundo (paleta [CategoryPalette]) e uma prévia da
 * etiqueta. A cor da letra é calculada (branco ou preto). "Adicionar" só fica ativo com
 * nome válido e cor escolhida, e vira "Salvando…" enquanto a Área é gravada na planilha.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddCategoryDialog(
    state: AddCategoryDialogState,
    onNameChange: (String) -> Unit,
    onColorSelect: (Long) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Popup que fica acima do teclado (o campo Nome abre o teclado).
    ImeAwareAlertDialog(
        onDismissRequest = { if (!state.isSaving) onDismiss() },
        title = { Text("Nova Área") },
        text = {
            // Lidos aqui dentro: o popup é outra janela, com foco e teclado próprios.
            val focusManager = LocalFocusManager.current
            val keyboardController = LocalSoftwareKeyboardController.current
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("Nome") },
                    singleLine = true,
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    // "Confirmar" do teclado só fecha o teclado: falta escolher a cor.
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        },
                    ),
                )
                Text(text = "Cor", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CategoryPalette.forEach { color ->
                        ColorSwatch(
                            color = color,
                            selected = color == state.backgroundColor,
                            onClick = { onColorSelect(color) },
                        )
                    }
                }
                val background = state.backgroundColor
                val content = state.contentColor
                if (background != null && content != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(text = "Prévia:", style = MaterialTheme.typography.bodyMedium)
                        CategoryTag(
                            category = ExpenseCategory(
                                name = state.name.trim().ifEmpty { PREVIEW_PLACEHOLDER_NAME },
                                backgroundColor = background,
                                contentColor = content,
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            contentPadding = ColorTagDefaults.LargePadding,
                        )
                    }
                }
                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.canConfirm) {
                Text(if (state.isSaving) "Salvando…" else "Adicionar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) { Text("Cancelar") }
        },
        modifier = modifier,
    )
}

/**
 * Bolinha de cor da paleta. A escolhida ganha borda e um ✓ na cor de letra que contrasta
 * com o fundo.
 */
@Composable
internal fun ColorSwatch(
    color: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(SWATCH_SIZE)
            .clip(CircleShape)
            .background(Color(color))
            .border(width = 3.dp, color = borderColor, shape = CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = "Cor ${color.toHexColor()}"
            },
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color(contrastingContentColor(color)),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private val SWATCH_SIZE = 36.dp

/** Texto da prévia enquanto o nome está vazio. */
private const val PREVIEW_PLACEHOLDER_NAME = "Nova Área"

// region Preview

@Preview(showBackground = true)
@Composable
private fun AddCategoryDialogPreview(
    @PreviewParameter(AddCategoryDialogStatePreviewParameterProvider::class) state: AddCategoryDialogState,
) {
    MeusGastosTheme(dynamicColor = false) {
        AddCategoryDialog(
            state = state,
            onNameChange = {},
            onColorSelect = {},
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ColorSwatchPreview(
    @PreviewParameter(ColorSwatchPreviewParameterProvider::class) data: ColorSwatchPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ColorSwatch(color = data.color, selected = data.selected, onClick = {})
    }
}

// endregion
