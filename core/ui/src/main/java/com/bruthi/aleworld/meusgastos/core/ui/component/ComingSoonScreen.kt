package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.ComingSoonScreenPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

/** Tela provisória para funcionalidades ainda não implementadas. */
@Composable
fun ComingSoonScreen(
    screenName: String,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize(),
    ) {
        Text(
            text = stringResource(R.string.coming_soon, screenName),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun ComingSoonScreenPreview(
    @PreviewParameter(ComingSoonScreenPreviewParameterProvider::class) screenName: String,
) {
    MeusGastosTheme(dynamicColor = false) {
        ComingSoonScreen(screenName = screenName)
    }
}

// endregion
