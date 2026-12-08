package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.ui.graphics.Color
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory

/**
 * Cores de cada área — as mesmas da formatação condicional da coluna Área na planilha
 * (ver `apps-script/Code.gs`). Letra branca, exceto em Presente.
 */
internal fun ExpenseCategory.colors(): FieldColors = when (this) {
    ExpenseCategory.FOOD -> FieldColors(Color(0xFF3D85C6), Color.White) // azul-escuro 1
    ExpenseCategory.COMMUNICATION -> FieldColors(Color(0xFF660000), Color.White) // vermelho-escuro 3
    ExpenseCategory.DOCUMENTS -> FieldColors(Color(0xFF783F04), Color.White)  // laranja-escuro 3
    ExpenseCategory.EDUCATION -> FieldColors(Color(0xFF38761D), Color.White)    // verde-escuro 2
    ExpenseCategory.OFFICE -> FieldColors(Color(0xFF134F5C), Color.White)  // ciano-escuro 2
    ExpenseCategory.SNACK -> FieldColors(Color(0xFFCC0000), Color.White)      // vermelho-escuro 1
    ExpenseCategory.LEISURE -> FieldColors(Color(0xFF00BE00), Color.White)
    ExpenseCategory.HOUSING -> FieldColors(Color(0xFF7F6000), Color.White)     // amarelo-escuro 3
    ExpenseCategory.OTHER -> FieldColors(Color(0xFFFF9900), Color.White)       // laranja
    ExpenseCategory.OBJECTS -> FieldColors(Color(0xFF6F7E1F), Color.White)
    ExpenseCategory.GIFT -> FieldColors(Color(0xFF00FFFF), Color.Black)    // ciano, letra preta
    ExpenseCategory.PENSION -> FieldColors(Color(0xFF674EA7), Color.White) // roxo-escuro 1
    ExpenseCategory.HEALTH -> FieldColors(Color(0xFFCC4125), Color.White)       // vermelho-cereja-claro 1
    ExpenseCategory.TRANSPORT -> FieldColors(Color(0xFF073763), Color.White)  // azul-escuro 3
    ExpenseCategory.CLOTHING -> FieldColors(Color(0xFF666666), Color.White)   // cinza-escuro 3
    ExpenseCategory.TRAVEL -> FieldColors(Color(0xFFFF00FF), Color.White)      // magenta
}
