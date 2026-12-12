package com.bruthi.aleworld.meusgastos.feature.add.presentation.component.dataprovider

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bruthi.aleworld.meusgastos.core.model.DefaultCategories
import com.bruthi.aleworld.meusgastos.core.model.DefaultPaymentMethods
import com.bruthi.aleworld.meusgastos.core.ui.color.FieldColors

/** Uma opção de preview: nome e cores (de uma Forma ou Área). */
data class ColoredOptionPreview(
    val name: String,
    val colors: FieldColors,
)

private val PAYMENT_METHOD_OPTIONS = DefaultPaymentMethods.all.map {
    ColoredOptionPreview(it.name, FieldColors(Color(it.backgroundColor), Color(it.contentColor)))
}

private val CATEGORY_OPTIONS = DefaultCategories.all.map {
    ColoredOptionPreview(it.name, FieldColors(Color(it.backgroundColor), Color(it.contentColor)))
}

/** Dados do grupo de etiquetas. */
data class ColoredChipGroupPreviewData(
    val label: String,
    val options: List<ColoredOptionPreview>,
    val selected: ColoredOptionPreview?,
    val errorText: String? = null,
    val collapsedOptions: List<ColoredOptionPreview>? = null,
    val expanded: Boolean = true,
)

private val COLLAPSED_CATEGORY_OPTIONS = CATEGORY_OPTIONS.take(5)

/**
 * Formas com uma escolhida, Áreas sem escolha, Áreas com o erro e Áreas recolhidas (só 5,
 * sem e com uma escolhida de fora) e expandidas.
 */
class ColoredChipGroupPreviewParameterProvider :
    PreviewParameterProvider<ColoredChipGroupPreviewData> {
    override val values: Sequence<ColoredChipGroupPreviewData> = sequenceOf(
        ColoredChipGroupPreviewData("Forma", PAYMENT_METHOD_OPTIONS, PAYMENT_METHOD_OPTIONS[1]),
        ColoredChipGroupPreviewData("Área", CATEGORY_OPTIONS, null),
        ColoredChipGroupPreviewData("Área", CATEGORY_OPTIONS, null, errorText = "Selecione a área"),
        ColoredChipGroupPreviewData(
            "Área",
            CATEGORY_OPTIONS,
            null,
            collapsedOptions = COLLAPSED_CATEGORY_OPTIONS,
            expanded = false,
        ),
        ColoredChipGroupPreviewData(
            "Área",
            CATEGORY_OPTIONS,
            CATEGORY_OPTIONS.last(),
            collapsedOptions = COLLAPSED_CATEGORY_OPTIONS,
            expanded = false,
        ),
        ColoredChipGroupPreviewData(
            "Área",
            CATEGORY_OPTIONS,
            null,
            collapsedOptions = COLLAPSED_CATEGORY_OPTIONS,
            expanded = true,
        ),
    )
}

/** Dados de uma etiqueta. */
data class ColoredChipPreviewData(
    val option: ColoredOptionPreview,
    val isSelected: Boolean,
    val isDimmed: Boolean,
)

/** Escolhida, sem escolha e apagada (outra escolhida). */
class ColoredChipPreviewParameterProvider : PreviewParameterProvider<ColoredChipPreviewData> {
    override val values: Sequence<ColoredChipPreviewData> = sequenceOf(
        ColoredChipPreviewData(CATEGORY_OPTIONS[0], isSelected = true, isDimmed = false),
        ColoredChipPreviewData(CATEGORY_OPTIONS[0], isSelected = false, isDimmed = false),
        ColoredChipPreviewData(CATEGORY_OPTIONS[0], isSelected = false, isDimmed = true),
    )
}

/** "Ver mais" e "Ver menos". */
class ExpandChipPreviewParameterProvider : PreviewParameterProvider<Boolean> {
    override val values: Sequence<Boolean> = sequenceOf(false, true)
}
