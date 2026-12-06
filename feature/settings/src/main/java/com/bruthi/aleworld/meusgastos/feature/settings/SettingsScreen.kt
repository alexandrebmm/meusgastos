package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
import com.bruthi.aleworld.meusgastos.core.ui.component.LabeledDropdown
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.feature.settings.dataprovider.ThemeModePreviewParameterProvider

/** Tela "Configurações": por enquanto, só a escolha do tema do app. */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    SettingsContent(
        themeMode = themeMode,
        onThemeModeChanged = viewModel::onThemeModeChanged,
        modifier = modifier,
    )
}

/**
 * Conteúdo da tela, sem ViewModel. Novas configurações entram aqui, uma abaixo da outra.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Configurações") }) },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
        ) {
            ThemeModeSetting(
                selected = themeMode,
                onSelected = onThemeModeChanged,
            )
        }
    }
}

/**
 * Linha "Tema do app   [menu suspenso]": o título à esquerda e o menu ocupando o resto
 * da largura. Ao tocar no menu, as opções abrem; a escolhida é aplicada na hora e o
 * menu fecha.
 */
@Composable
internal fun ThemeModeSetting(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        Text(
            text = "Tema do app",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(.5f)
        )
        LabeledDropdown(
            label = null,
            options = ThemeModeOptions.keys.toList(),
            selected = selected,
            optionLabel = { mode -> ThemeModeOptions.getValue(mode) },
            onSelected = onSelected,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.weight(.5f),
        )
    }
}

/** Opções na ordem em que aparecem no menu. */
private val ThemeModeOptions = linkedMapOf(
    ThemeMode.DARK to "Dark",
    ThemeMode.LIGHT to "Light",
    ThemeMode.SYSTEM to "Padrão do sistema",
)

// region Preview

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview(
    @PreviewParameter(ThemeModePreviewParameterProvider::class) themeMode: ThemeMode,
) {
    MeusGastosTheme(darkTheme = themeMode == ThemeMode.DARK, dynamicColor = false) {
        SettingsContent(
            themeMode = themeMode,
            onThemeModeChanged = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ThemeModeSettingPreview(
    @PreviewParameter(ThemeModePreviewParameterProvider::class) themeMode: ThemeMode,
) {
    MeusGastosTheme(darkTheme = themeMode == ThemeMode.DARK, dynamicColor = false) {
        ThemeModeSetting(
            selected = themeMode,
            onSelected = {},
        )
    }
}

// endregion
