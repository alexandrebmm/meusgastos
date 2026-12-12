package com.bruthi.aleworld.meusgastos.core.data.domain.service

import com.bruthi.aleworld.meusgastos.core.model.AppError

/**
 * Avisa o usuário (notificação) que a planilha recusou uma operação da fila de envio (ex.:
 * a linha do ressarcimento não existe mais). Implementado pelo `:app`, que tem o ícone e a
 * tela a abrir; o mesmo motivo também aparece no aviso da tela "Listar".
 */
interface SyncProblemNotifier {
    fun notifyRejected(error: AppError)
}
