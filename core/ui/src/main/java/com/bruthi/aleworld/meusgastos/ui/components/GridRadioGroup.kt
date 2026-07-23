package com.bruthi.aleworld.meusgastos.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Grupo de radio buttons organizado em grade (por padrão 3 colunas). Usado quando as
 * opções são poucas o bastante para caberem todas na tela sem rolagem, ao contrário de
 * [LabeledDropdown], que é melhor para listas longas.
 */
@Composable
fun <T> GridRadioGroup(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 3,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Column(modifier = Modifier.selectableGroup()) {
            options.chunked(columns).forEach { rowOptions ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowOptions.forEach { option ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .selectable(
                                    selected = option == selected,
                                    onClick = { onSelected(option) },
                                    role = Role.RadioButton,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = option == selected, onClick = null)
                            Text(optionLabel(option), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    repeat(columns - rowOptions.size) {
                        Spacer(modifier = Modifier.weight(1f).width(0.dp))
                    }
                }
            }
        }
    }
}
