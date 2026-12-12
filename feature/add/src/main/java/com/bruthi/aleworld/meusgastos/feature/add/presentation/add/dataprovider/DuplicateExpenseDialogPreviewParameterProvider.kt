package com.bruthi.aleworld.meusgastos.feature.add.presentation.add.dataprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Avisos de gasto repetido: hoje e numa data anterior. */
class DuplicateExpenseDialogPreviewParameterProvider : PreviewParameterProvider<String> {
    override val values: Sequence<String> = sequenceOf(
        "Parece repetido: já existe um gasto de € 12,50 em \"Pingo Doce\" hoje. Salvar mesmo assim?",
        "Parece repetido: já existe um gasto de € 3,20 em \"Pastelaria\" no dia 03/12/2026. " +
            "Salvar mesmo assim?",
    )
}
