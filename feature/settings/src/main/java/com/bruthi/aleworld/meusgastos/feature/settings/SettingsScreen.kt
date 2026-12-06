package com.bruthi.aleworld.meusgastos.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruthi.aleworld.meusgastos.core.model.ThemeMode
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
 * "Tema da app ( ) Dark ( ) Light ( ) Padrão do sistema": o título e as opções ficam na
 * mesma linha e quebram para a linha de baixo quando não cabem na tela.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ThemeModeSetting(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        itemVerticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        Text(
            text = "Tema da app",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(end = 8.dp),
        )
        ThemeModeOptions.forEach { (mode, label) ->
            val isSelected = mode == selected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .selectable(
                        selected = isSelected,
                        onClick = { onSelected(mode) },
                        role = Role.RadioButton,
                    )
                    .padding(end = 8.dp),
            ) {
                RadioButton(selected = isSelected, onClick = null, modifier = Modifier.padding(12.dp))
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** Opções na ordem em que aparecem na tela. */
private val ThemeModeOptions = listOf(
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
