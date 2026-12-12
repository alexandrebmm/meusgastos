package com.bruthi.aleworld.meusgastos.feature.add.presentation.edit

import com.bruthi.aleworld.meusgastos.core.ui.text.UiText
import com.bruthi.aleworld.meusgastos.feature.add.presentation.add.AddExpenseUiState
import java.time.YearMonth

/** Estado da tela "Editar despesa". */
data class EditExpenseUiState(
    /** Os campos, iguais aos da tela de adicionar. */
    val form: AddExpenseUiState = AddExpenseUiState(),
    /** Mês do gasto: a nova data precisa ser dele. Null enquanto carrega. */
    val month: YearMonth? = null,
    /** true enquanto o gasto é lido do celular. */
    val isLoading: Boolean = true,
    /** true se o gasto não existe mais no celular (ex.: substituído por uma sincronização). */
    val notFound: Boolean = false,
    /** Falha ao gravar (snackbar); null sem erro. */
    val errorMessage: UiText? = null,
)

sealed interface EditExpenseEvent {
    data object Saved : EditExpenseEvent
}
