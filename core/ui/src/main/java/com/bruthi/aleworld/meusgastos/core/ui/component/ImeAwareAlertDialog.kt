package com.bruthi.aleworld.meusgastos.core.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bruthi.aleworld.meusgastos.core.ui.R
import com.bruthi.aleworld.meusgastos.core.ui.theme.MeusGastosTheme
import com.bruthi.aleworld.meusgastos.core.ui.theme.dataprovider.DarkThemePreviewParameterProvider

/**
 * Popup com a mesma aparência e os mesmos espaços do AlertDialog do Material 3, mas que
 * respeita o teclado.
 *
 * Com o app de ponta a ponta (obrigatório no Android 15 com targetSdk 35), a janela do
 * AlertDialog não encolhe quando o teclado abre, e a parte de baixo do popup (campos e
 * botões) fica escondida. Aqui o popup ocupa a janela inteira e fica acima do teclado e das
 * barras do sistema (imePadding/systemBarsPadding); o conteúdo de [text] encolhe e rola
 * quando não cabe (quem chama deve deixá-lo rolável, ex.: com verticalScroll).
 *
 * Tocar fora do popup chama [onDismissRequest] se [dismissOnClickOutside] for true.
 */
@Composable
fun ImeAwareAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (dismissOnClickOutside) onDismissRequest() },
                )
                .systemBarsPadding()
                .imePadding()
                .padding(DialogOuterPadding),
        ) {
            // O Surface do Material 3 não deixa o toque "vazar" para o fundo, então tocar
            // dentro do popup não o fecha.
            Surface(
                shape = AlertDialogDefaults.shape,
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                modifier = modifier.widthIn(min = DialogMinWidth, max = DialogMaxWidth),
            ) {
                Column(modifier = Modifier.padding(DialogInnerPadding)) {
                    title?.let {
                        CompositionLocalProvider(
                            LocalContentColor provides AlertDialogDefaults.titleContentColor,
                        ) {
                            ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                                Box(Modifier.padding(bottom = 16.dp)) { it() }
                            }
                        }
                    }
                    text?.let {
                        CompositionLocalProvider(
                            LocalContentColor provides AlertDialogDefaults.textContentColor,
                        ) {
                            ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                                // fill = false: ocupa só o necessário, mas encolhe (e rola)
                                // quando o teclado deixa pouco espaço.
                                Box(
                                    Modifier
                                        .weight(1f, fill = false)
                                        .padding(bottom = 24.dp),
                                ) { it() }
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        dismissButton?.invoke()
                        confirmButton()
                    }
                }
            }
        }
    }
}

private val DialogOuterPadding = 24.dp
private val DialogInnerPadding = 24.dp
private val DialogMinWidth = 280.dp
private val DialogMaxWidth = 560.dp

// region Preview

@Preview(showBackground = true)
@Composable
private fun ImeAwareAlertDialogPreview(
    @PreviewParameter(DarkThemePreviewParameterProvider::class) darkTheme: Boolean,
) {
    MeusGastosTheme(darkTheme = darkTheme, dynamicColor = false) {
        ImeAwareAlertDialog(
            onDismissRequest = {},
            title = { Text("Título do popup") },
            text = { Text("Conteúdo do popup, que encolhe e rola quando o teclado abre.") },
            confirmButton = { TextButton(onClick = {}) { Text(stringResource(R.string.action_confirm)) } },
            dismissButton = { TextButton(onClick = {}) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

// endregion
