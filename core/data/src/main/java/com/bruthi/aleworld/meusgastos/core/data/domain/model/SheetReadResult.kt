package com.bruthi.aleworld.meusgastos.core.data.domain.model

import com.bruthi.aleworld.meusgastos.core.model.AppError

/** Resultado de uma leitura da planilha que só grava no celular o que veio de lá. */
sealed interface SheetReadResult {
    data object Success : SheetReadResult

    /** [error]: o motivo, exibido pela apresentação. */
    data class Failure(val error: AppError) : SheetReadResult
}
