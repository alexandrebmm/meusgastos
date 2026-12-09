package com.bruthi.aleworld.meusgastos.core.ui.color

import androidx.compose.ui.graphics.Color
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod

/**
 * Cores da Forma: as gravadas com ela (tabela de Formas no celular e colunas G e H da aba
 * Configurações), as mesmas da formatação condicional da coluna Forma na planilha.
 */
fun PaymentMethod.colors(): FieldColors =
    FieldColors(container = Color(backgroundColor), content = Color(contentColor))
