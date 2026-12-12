package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.component.dataprovider.HideAmountsActionPreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.ui.icon.PasswordVisibilityIcons
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme

/**
 * Botão de olho das barras superiores ("Listar" e "Detalhes"): liga/desliga "Ocultar
 * valores". Olho aberto com os valores visíveis; olho cortado com os valores ocultos.
 */
@Composable
fun HideAmountsAction(
    hidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (hidden) {
                PasswordVisibilityIcons.VisibilityOff
            } else {
                PasswordVisibilityIcons.Visibility
            },
            contentDescription = stringResource(if (hidden) R.string.show_amounts else R.string.hide_amounts),
        )
    }
}

// region Preview

@Preview(showBackground = true)
@Composable
private fun HideAmountsActionPreview(
    @PreviewParameter(HideAmountsActionPreviewParameterProvider::class) hidden: Boolean,
) {
    MeusGastosTheme(dynamicColor = false) {
        HideAmountsAction(hidden = hidden, onClick = {})
    }
}

// endregion
