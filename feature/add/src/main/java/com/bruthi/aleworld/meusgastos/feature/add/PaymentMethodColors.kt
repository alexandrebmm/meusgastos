package com.bruthi.aleworld.meusgastos.feature.add

import androidx.compose.ui.graphics.Color
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod

/**
 * Cores de cada forma de pagamento — as mesmas da formatação condicional da coluna
 * Forma na planilha (ver `apps-script/Code.gs`).
 */
internal data class PaymentMethodColors(
    val container: Color,
    val content: Color,
)

internal fun PaymentMethod.colors(): PaymentMethodColors = when (this) {
    PaymentMethod.ACTIVOBANK -> PaymentMethodColors(Color(0xFFC9DAF8), Color.Black) // azul-centáurea-claro 3
    PaymentMethod.COVERFLEX -> PaymentMethodColors(Color(0xFFE06666), Color.White)  // vermelho-claro 1
    PaymentMethod.DINHEIRO -> PaymentMethodColors(Color(0xFF93C47D), Color.Black)   // verde-claro 1
    PaymentMethod.THIAGO -> PaymentMethodColors(Color(0xFFFCE8B2), Color.Black)
    PaymentMethod.MONTEPIO -> PaymentMethodColors(Color(0xFFFFD966), Color.Black)   // amarelo-claro 1
    PaymentMethod.REVOLUT -> PaymentMethodColors(Color(0xFFB7B7B7), Color.Black)    // cinza-escuro 1
}
