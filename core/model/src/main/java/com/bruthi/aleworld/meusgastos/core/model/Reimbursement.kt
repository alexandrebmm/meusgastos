package com.bruthi.aleworld.meusgastos.core.model

/** Começo do Local de uma linha de ressarcimento (ex.: "ressarcimento Thiago"). */
const val REIMBURSEMENT_PLACE_PREFIX = "ressarcimento"

/**
 * true se [place] é o Local de uma linha de ressarcimento, com maiúscula ou não. Serve
 * para reconhecer essas linhas ao ler a planilha, onde não há outra marcação.
 */
fun isReimbursementPlace(place: String): Boolean =
    place.trim().startsWith(REIMBURSEMENT_PLACE_PREFIX, ignoreCase = true)
