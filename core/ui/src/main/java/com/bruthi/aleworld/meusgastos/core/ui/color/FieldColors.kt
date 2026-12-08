package com.bruthi.aleworld.meusgastos.core.ui.color

import androidx.compose.ui.graphics.Color

/**
 * Par de cores (fundo e texto) de uma Forma ou Área, iguais às da planilha. Usado para
 * destacar a opção escolhida na tela de adicionar e as etiquetas da tela de listagem.
 */
data class FieldColors(
    val container: Color,
    val content: Color,
)
