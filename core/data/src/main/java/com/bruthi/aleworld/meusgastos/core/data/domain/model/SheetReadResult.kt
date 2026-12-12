package com.bruthi.aleworld.meusgastos.core.data.domain.model

/** Resultado de uma leitura da planilha que só grava no celular o que veio de lá. */
sealed interface SheetReadResult {
    data object Success : SheetReadResult

    /** [message] já pronta para exibir ao usuário. */
    data class Failure(val message: String) : SheetReadResult
}
