package com.bruthi.aleworld.meusgastos.feature.settings.presentation

/** Estado de uma tela cheia de lista editável (ex.: "Áreas"). */
data class ColoredListUiState(
    /** Itens na ordem da planilha (aba Configurações). */
    val items: List<ColoredItem> = emptyList(),
    /** Remoção em andamento, confirmação pendente e erro. */
    val listState: ColoredItemsDialogState = ColoredItemsDialogState(),
    /** Popup de criação (ex.: "Nova Área"); null com o popup fechado. */
    val addDialog: AddColoredItemDialogState? = null,
)
