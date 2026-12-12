package com.bruthi.aleworld.meusgastos.feature.settings.presentation

import android.content.ClipData
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

/**
 * Devolve uma função que copia o script para a área de transferência do celular e, em
 * seguida, chama `onCopied`. Usada pelo guia do primeiro acesso e pelo popup da URL.
 */
@Composable
internal fun rememberAppsScriptCopier(): (code: String, onCopied: () -> Unit) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope) {
        { code: String, onCopied: () -> Unit ->
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Code.gs", code)))
                onCopied()
            }
        }
    }
}
