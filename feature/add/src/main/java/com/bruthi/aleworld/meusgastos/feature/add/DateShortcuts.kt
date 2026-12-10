package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.dataprovider.DateShortcutsPreviewData
import com.bruthi.aleworld.meusgastos.feature.add.dataprovider.DateShortcutsPreviewParameterProvider
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBr = Locale("pt", "BR")
private val FullDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM", PtBr)
private val ShortDateFormatter = DateTimeFormatter.ofPattern("dd/MM", PtBr)

/**
 * Data em um toque: "Hoje" e "Ontem" (os casos mais comuns) e um terceiro botão que abre o
 * calendário para qualquer outra data (e passa a mostrá-la, ex.: "03/12"). Acima, a data
 * escolhida por extenso, para conferir. Botões maiores que o padrão (48 dp de altura,
 * texto maior), para acertar o toque com facilidade.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun DateShortcuts(
    date: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val yesterday = today.minusDays(1)
    val isOtherDate = date != today && date != yesterday

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = "Data · " + date.format(FullDateFormatter).replaceFirstChar { it.titlecase(PtBr) },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = date == today,
                onClick = { onDateSelected(today) },
                label = { DateChipLabel("Hoje") },
                modifier = Modifier.height(DATE_CHIP_HEIGHT),
            )
            FilterChip(
                selected = date == yesterday,
                onClick = { onDateSelected(yesterday) },
                label = { DateChipLabel("Ontem") },
                modifier = Modifier.height(DATE_CHIP_HEIGHT),
            )
            FilterChip(
                selected = isOtherDate,
                onClick = { showCalendar = true },
                label = { DateChipLabel(if (isOtherDate) date.format(ShortDateFormatter) else "Outra data") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(DATE_CHIP_ICON_SIZE),
                    )
                },
                modifier = Modifier.height(DATE_CHIP_HEIGHT),
            )
        }
    }

    if (showCalendar) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showCalendar = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showCalendar = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showCalendar = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

/** Texto dos botões de data, maior que o padrão dos chips. */
@Composable
private fun DateChipLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

private val DATE_CHIP_HEIGHT = 48.dp
private val DATE_CHIP_ICON_SIZE = 22.dp

// region Preview

@Preview(showBackground = true)
@Composable
private fun DateShortcutsPreview(
    @PreviewParameter(DateShortcutsPreviewParameterProvider::class) data: DateShortcutsPreviewData,
) {
    MeusGastosTheme(dynamicColor = false) {
        DateShortcuts(date = data.date, onDateSelected = {}, today = data.today)
    }
}

// endregion
