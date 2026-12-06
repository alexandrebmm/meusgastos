package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.sp
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.LabeledDropdownPreviewData
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.LabeledDropdownPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

private val AmountFontSize = 20.sp

/**
 * Versão em que quem chama controla se o menu está aberto ([expanded]). Permite, por
 * exemplo, abrir o menu a partir do botão de ação do teclado de outro campo.
 *
 * [containerColor] pinta o fundo do campo fechado e [contentColor] é usada no texto
 * selecionado e na seta. O rótulo mantém a cor do tema, porque fica sobre a borda (fora
 * do fundo). Os itens do menu aberto usam sempre as cores normais do app. Sem essas
 * cores (o padrão), o campo mantém o visual tradicional.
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
        OutlinedTextField(
            value = selected?.let(optionLabel) ?: "",
            onValueChange = {},
            readOnly = true,
            label = label?.let { { Text(it) } },
            textStyle = LocalTextStyle.current.copy(fontSize = AmountFontSize),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = isError,
            supportingText = supportingText?.let { { Text(it) } },
            colors = fieldColors,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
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
            label = "Área",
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
        )
    }
}

// endregion
