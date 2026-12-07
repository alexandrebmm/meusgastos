package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.dataprovider.ReimbursementFieldPreviewData
import com.bruthi.aleworld.meusgastos.feature.add.dataprovider.ReimbursementFieldPreviewParameterProvider

/**
 * "[ ] Requer ressarcimento?" — quando marcado, aparece à frente o campo "Quem?" (uma
 * única linha) para digitar o nome. Por enquanto, só guarda o estado no ViewModel.
 *
 * O ícone à direita do "Quem?" apaga o nome, coloca o foco no campo e abre o teclado
 * para digitar outro.
 */
@Composable
internal fun ReimbursementField(
    requiresReimbursement: Boolean,
    onRequiresReimbursementChanged: (Boolean) -> Unit,
    person: String,
    onPersonChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val personFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        // Checkbox + texto formam um único alvo de toque.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .toggleable(
                    value = requiresReimbursement,
                    onValueChange = onRequiresReimbursementChanged,
                    role = Role.Checkbox,
                )
                .padding(end = 4.dp),
        ) {
            Checkbox(checked = requiresReimbursement, onCheckedChange = null, modifier = Modifier.padding(12.dp))
            Text(text = "Requer ressarcimento?", style = MaterialTheme.typography.bodyLarge)
        }

        if (requiresReimbursement) {
            OutlinedTextField(
                value = person,
                onValueChange = onPersonChanged,
                label = { Text("Quem?") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            onPersonChanged("")
                            personFocusRequester.requestFocus()
                            keyboardController?.show()
                        },
                    ) {
                        Icon(Icons.Filled.Clear, contentDescription = "Apagar o nome e digitar outro")
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(personFocusRequester),
            )
        }
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ReimbursementFieldPreview(
    @PreviewParameter(ReimbursementFieldPreviewParameterProvider::class) data: ReimbursementFieldPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        ReimbursementField(
            requiresReimbursement = data.requiresReimbursement,
            onRequiresReimbursementChanged = {},
            person = data.person,
            onPersonChanged = {},
        )
    }
}

// endregion
