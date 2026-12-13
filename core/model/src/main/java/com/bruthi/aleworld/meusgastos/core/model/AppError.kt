package com.bruthi.aleworld.meusgastos.core.model

/**
 * Motivo de uma falha que o usuário precisa ver (ex.: sem internet, senha recusada). As
 * camadas de dados e de domínio devolvem só o motivo; o texto exibido fica nos recursos
 * (`strings.xml` do `:core:ui`, ver `AppError.toUiText()`).
 */
sealed interface AppError {
    /** A URL do Apps Script não foi informada nas Configurações. */
    data object MissingAppsScriptUrl : AppError

    /** Não há senha da planilha salva no celular. */
    data object MissingPassword : AppError

    /** A senha salva no celular não confere com a da planilha. */
    data object WrongPassword : AppError

    /** Igual a [WrongPassword], mas no aviso da sincronização (pede para atualizá-la). */
    data object WrongPasswordUpdateInSettings : AppError

    /** A aba do mês não existe mais na planilha. */
    data object MonthSheetNotFound : AppError

    /** A planilha recusou a operação; [detail] é o motivo que ela devolveu, se houver. */
    data class SheetRejected(val detail: String?) : AppError

    /** A planilha respondeu com uma página (login do Google, erro) em vez de dados. */
    data object HtmlResponse : AppError

    /** Falha de rede (sem internet, tempo esgotado etc.). */
    data object NoConnection : AppError

    /** Qualquer outro erro ao falar com a planilha. */
    data object Unexpected : AppError

    /** O gasto não está mais no celular. */
    data object ExpenseNotFound : AppError

    /** Ao editar, a data saiu do mês do gasto. */
    data object DateMustStayInMonth : AppError

    /** O gasto ainda não tem a identificação da linha da planilha. */
    data object MissingSheetRowId : AppError

    /** Nome de Área vazio. */
    data object EmptyCategoryName : AppError

    /** Já existe uma Área com esse nome. */
    data object CategoryAlreadyExists : AppError

    /** Não dá para remover a última Área. */
    data object LastCategory : AppError

    /** Nome de Forma vazio. */
    data object EmptyPaymentMethodName : AppError

    /** Já existe uma Forma com esse nome. */
    data object PaymentMethodAlreadyExists : AppError

    /** Não dá para remover a última Forma. */
    data object LastPaymentMethod : AppError

    /** A linha do ressarcimento não foi encontrada na aba do mês da planilha. */
    data object ReimbursementRowNotFound : AppError

    /** A planilha não removeu as Formas [names]: há gastos com elas lá. */
    data class PaymentMethodsInUse(val names: List<String>) : AppError

    /** O mês está encerrado (finalizado): não aceita gastos novos nem edições. */
    data object MonthClosed : AppError

    /** Só meses que já terminaram podem ser finalizados. */
    data object MonthNotPast : AppError

    /**
     * O mês não pode ser finalizado porque não está sincronizado: não está no celular ou
     * ainda tem gastos ou alterações que não foram para a planilha.
     */
    data object MonthNotSynced : AppError

    /** O mês não pode ser finalizado porque ainda tem ressarcimentos pendentes. */
    data object PendingReimbursementsInMonth : AppError
}

/** Exceção que carrega um [AppError] (para quem trabalha com `Result`). */
class AppErrorException(val error: AppError) : Exception(error.toString())

/** O [AppError] desta exceção ou, para qualquer outra, [AppError.Unexpected]. */
fun Throwable.toAppError(): AppError = (this as? AppErrorException)?.error ?: AppError.Unexpected
