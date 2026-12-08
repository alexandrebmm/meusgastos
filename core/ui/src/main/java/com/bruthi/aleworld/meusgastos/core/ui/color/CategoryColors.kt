package com.bruthi.aleworld.meusgastos.core.ui.color

import androidx.compose.ui.graphics.Color
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory

/**
 * Cores da Área: as gravadas com ela (tabela de Áreas no celular e coluna C da planilha),
 * as mesmas da formatação condicional da coluna Área na planilha.
 */
fun ExpenseCategory.colors(): FieldColors =
    FieldColors(container = Color(backgroundColor), content = Color(contentColor))
