package com.bruthi.aleworld.meusgastos.feature.add.presentation.component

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
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.DateShortcutsPreviewData
import com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider.DateShortcutsPreviewParameterProvider
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBr = Locale("pt", "BR")
private val FullDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM", PtBr)
private val ShortDateFormatter = DateTimeFormatter.ofPattern("dd/MM", PtBr)

/**
 * Data em um toque: "Hoje" e "Ontem" (os casos mais comuns) e um terceiro botão que abre o
 * calendário para qualquer outra data (e passa a mostrá-la, ex.: "03/12"). Acima, a data
 * escolhida por extenso, para conferir.
 *
 * Com [allowedMonth] (edição de um gasto), só dá para escolher dias desse mês: "Hoje" e
 * "Ontem" só aparecem se forem dele, e o calendário só aceita dias dele. Botões maiores que o padrão (48 dp de altura,
 * texto maior), para acertar o toque com facilidade.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun DateShortcuts(
    date: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    allowedMonth: YearMonth? = null,
) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val yesterday = today.minusDays(1)
    val showsToday = allowedMonth == null || YearMonth.from(today) == allowedMonth
    val showsYesterday = allowedMonth == null || YearMonth.from(yesterday) == allowedMonth
    val isOtherDate = !(showsToday && date == today) && !(showsYesterday && date == yesterday)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(
                R.string.date_label_with_value,
                date.format(FullDateFormatter).replaceFirstChar { it.titlecase(PtBr) },
            ),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showsToday) {
                FilterChip(
                    selected = date == today,
                    onClick = { onDateSelected(today) },
                    label = { DateChipLabel(stringResource(R.string.date_today)) },
                    modifier = Modifier.height(DATE_CHIP_HEIGHT),
                )
            }
            if (showsYesterday) {
                FilterChip(
                    selected = date == yesterday,
                    onClick = { onDateSelected(yesterday) },
                    label = { DateChipLabel(stringResource(R.string.date_yesterday)) },
                    modifier = Modifier.height(DATE_CHIP_HEIGHT),
                )
            }
            FilterChip(
                selected = isOtherDate,
                onClick = { showCalendar = true },
                label = { DateChipLabel(if (isOtherDate) date.format(ShortDateFormatter) else stringResource(R.string.date_other)) },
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
        val selectableDates = remember(allowedMonth) { allowedMonth.toSelectableDates() }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = selectableDates,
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
                ) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showCalendar = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

/** Sem mês: qualquer dia. Com mês: só os dias dele. */
@OptIn(ExperimentalMaterial3Api::class)
private fun YearMonth?.toSelectableDates(): SelectableDates {
    val month = this ?: return DatePickerDefaults.AllDates
    return object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean =
            YearMonth.from(Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC)) == month

        override fun isSelectableYear(year: Int): Boolean = year == month.year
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
        DateShortcuts(
            date = data.date,
            onDateSelected = {},
            today = data.today,
            allowedMonth = data.allowedMonth,
        )
    }
}

// endregion
