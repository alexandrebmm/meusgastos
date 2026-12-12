package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.LabeledDropdownPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.LabeledDropdownPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

private val AmountFontSize = 20.sp

/** Metade da altura do rótulo que fica sobre a borda (mesmo valor do OutlinedTextField). */
private val LabelTopPadding = 8.dp

/**
 * Versão em que quem chama controla se o menu está aberto ([expanded]). Permite, por
 * exemplo, abrir o menu a partir do botão de ação do teclado de outro campo.
 *
 * [containerColor] pinta o fundo do campo fechado e [contentColor] é usada no texto
 * selecionado e na seta. O rótulo mantém a cor do tema, porque fica sobre a borda (fora
 * do fundo). Os itens do menu aberto usam sempre as cores normais do app. Sem essas
 * cores (o padrão), o campo mantém o visual tradicional.
 *
 * O texto selecionado e os itens do menu ficam sempre em uma única linha, cortados com
 * "…" no fim quando não cabem (ex.: "Padrão do sistema" num menu estreito).
 *
 * [label] pode ser null quando o título fica fora do campo (ex.: "Tema do app" à esquerda
 * do menu, na tela de Configurações).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> LabeledDropdown(
    label: String?,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
) {
    val fieldColors = if (containerColor.isSpecified && contentColor.isSpecified) {
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            errorContainerColor = containerColor,
            focusedTextColor = contentColor,
            unfocusedTextColor = contentColor,
            errorTextColor = contentColor,
            focusedTrailingIconColor = contentColor,
            unfocusedTrailingIconColor = contentColor,
            errorTrailingIconColor = contentColor,
        )
    } else {
        OutlinedTextFieldDefaults.colors()
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier.fillMaxWidth(),
    ) {
        // Campo montado com BasicTextField + a decoração do OutlinedTextField para que o texto
        // selecionado fique SEMPRE em uma linha e seja cortado com "…" no fim (o
        // OutlinedTextField quebra a linha ou rola o texto, o que mexe no layout).
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused by interactionSource.collectIsFocusedAsState()
        val selectedText = selected?.let(optionLabel) ?: ""
        val textColor = when {
            isError -> fieldColors.errorTextColor
            isFocused -> fieldColors.focusedTextColor
            else -> fieldColors.unfocusedTextColor
        }
        val textStyle = LocalTextStyle.current.copy(fontSize = AmountFontSize, color = textColor)
        BasicTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            textStyle = textStyle,
            interactionSource = interactionSource,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                // Espaço para o rótulo que fica sobre a borda, como no OutlinedTextField.
                .then(if (label != null) Modifier.padding(top = LabelTopPadding) else Modifier)
                .defaultMinSize(
                    minWidth = OutlinedTextFieldDefaults.MinWidth,
                    minHeight = OutlinedTextFieldDefaults.MinHeight,
                )
                .fillMaxWidth(),
            decorationBox = { _ ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = selectedText,
                    innerTextField = {
                        Text(
                            text = selectedText,
                            style = textStyle,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    enabled = true,
                    singleLine = true,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactionSource,
                    isError = isError,
                    label = label?.let { { Text(it) } },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    supportingText = supportingText?.let { { Text(it) } },
                    colors = fieldColors,
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = true,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = fieldColors,
                        )
                    },
                )
            },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = optionLabel(option),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    onClick = {
                        onExpandedChange(false)
                        onSelected(option)
                    },
                )
            }
        }
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun LabeledDropdownPreview(
    @PreviewParameter(LabeledDropdownPreviewParameterProvider::class) data: LabeledDropdownPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        LabeledDropdown(
            label = stringResource(R.string.label_category),
            options = data.options,
            selected = data.selected,
            optionLabel = { it },
            onSelected = {},
            expanded = false,
            onExpandedChange = {},
            isError = data.supportingText != null,
            supportingText = data.supportingText,
            containerColor = data.containerColor,
            contentColor = data.contentColor,
            modifier = Modifier.widthIn(max = data.maxWidth),
        )
    }
}

// endregion
