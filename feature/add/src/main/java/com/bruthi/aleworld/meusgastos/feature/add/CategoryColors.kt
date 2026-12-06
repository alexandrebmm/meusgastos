package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.ui.graphics.Color
import com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory

/**
 * Cores de cada área — as mesmas da formatação condicional da coluna Área na planilha
 * (ver `apps-script/Code.gs`). Letra branca, exceto em Presente.
 */
internal fun ExpenseCategory.colors(): FieldColors = when (this) {
    ExpenseCategory.ALIMENTACAO -> FieldColors(Color(0xFF3D85C6), Color.White) // azul-escuro 1
    ExpenseCategory.COMUNICACAO -> FieldColors(Color(0xFF660000), Color.White) // vermelho-escuro 3
    ExpenseCategory.DOCUMENTOS -> FieldColors(Color(0xFF783F04), Color.White)  // laranja-escuro 3
    ExpenseCategory.EDUCACAO -> FieldColors(Color(0xFF38761D), Color.White)    // verde-escuro 2
    ExpenseCategory.ESCRITORIO -> FieldColors(Color(0xFF134F5C), Color.White)  // ciano-escuro 2
    ExpenseCategory.LANCHE -> FieldColors(Color(0xFFCC0000), Color.White)      // vermelho-escuro 1
    ExpenseCategory.LAZER -> FieldColors(Color(0xFF00BE00), Color.White)
    ExpenseCategory.MORADIA -> FieldColors(Color(0xFF7F6000), Color.White)     // amarelo-escuro 3
    ExpenseCategory.OUTRO -> FieldColors(Color(0xFFFF9900), Color.White)       // laranja
    ExpenseCategory.OBJETOS -> FieldColors(Color(0xFF6F7E1F), Color.White)
    ExpenseCategory.PRESENTE -> FieldColors(Color(0xFF00FFFF), Color.Black)    // ciano, letra preta
    ExpenseCategory.PREVIDENCIA -> FieldColors(Color(0xFF674EA7), Color.White) // roxo-escuro 1
    ExpenseCategory.SAUDE -> FieldColors(Color(0xFFCC4125), Color.White)       // vermelho-cereja-claro 1
    ExpenseCategory.TRANSPORTE -> FieldColors(Color(0xFF073763), Color.White)  // azul-escuro 3
    ExpenseCategory.VESTUARIO -> FieldColors(Color(0xFF666666), Color.White)   // cinza-escuro 3
    ExpenseCategory.VIAGEM -> FieldColors(Color(0xFFFF00FF), Color.White)      // magenta
}
