package com.bruthi.aleworld.meusgastos.feature.details

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.bruthi.aleworld.meusgastos.core.ui.component.ComingSoonScreen
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.core.ui.theme.dataprovider.DarkThemePreviewParameterProvider

/** Tela "Detalhes". Por enquanto só exibe o aviso de que a funcionalidade está chegando. */
@Composable
fun DetailsScreen(modifier: Modifier = Modifier) {
    ComingSoonScreen(screenName = "Detalhes", modifier = modifier)
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun DetailsScreenPreview(
    @PreviewParameter(DarkThemePreviewParameterProvider::class) darkTheme: Boolean,
) {
    MeusGastosTheme(darkTheme = darkTheme, dynamicColor = false) {
        DetailsScreen()
    }
}

// endregion
