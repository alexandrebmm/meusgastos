package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.ui.graphics.Color
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod

/**
 * Cores de cada forma de pagamento — as mesmas da formatação condicional da coluna
 * Forma na planilha (ver `apps-script/Code.gs`).
 */
internal fun PaymentMethod.colors(): FieldColors = when (this) {
    PaymentMethod.ACTIVOBANK -> FieldColors(Color(0xFFC9DAF8), Color.Black) // azul-centáurea-claro 3
    PaymentMethod.COVERFLEX -> FieldColors(Color(0xFFE06666), Color.White)  // vermelho-claro 1
    PaymentMethod.DINHEIRO -> FieldColors(Color(0xFF93C47D), Color.Black)   // verde-claro 1
    PaymentMethod.THIAGO -> FieldColors(Color(0xFFFCE8B2), Color.Black)
    PaymentMethod.MONTEPIO -> FieldColors(Color(0xFFFFD966), Color.Black)   // amarelo-claro 1
    PaymentMethod.REVOLUT -> FieldColors(Color(0xFFB7B7B7), Color.Black)    // cinza-escuro 1
}
