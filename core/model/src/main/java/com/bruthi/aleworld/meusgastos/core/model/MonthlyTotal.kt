package com.bruthi.aleworld.meusgastos.core.model

import java.math.BigDecimal
import java.time.YearMonth

/**
 * Total de um mês na tela "Detalhes".
 *
 * Com [isOnDevice], o mês tem gastos no celular e [total] é a soma deles, como no rodapé
 * da tela "Listar": um ressarcimento ligado a um gasto conta no mês do gasto original, e
 * linhas sem valor não somam nada.
 *
 * Sem [isOnDevice], o mês só existe na planilha: [total] é o valor da célula B1 da aba,
 * ou null enquanto ele não for trazido ("Sincronizar").
 *
 * Com [isClosed], o mês foi finalizado ("encerrado"): fica só para consulta, sem gastos
 * novos nem edições.
 */
data class MonthlyTotal(
    val month: YearMonth,
    val total: BigDecimal?,
    val isOnDevice: Boolean = true,
    val isClosed: Boolean = false,
)
