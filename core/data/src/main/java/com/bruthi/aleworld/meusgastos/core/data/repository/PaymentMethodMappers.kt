package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.database.PaymentMethodEntity
import com.bruthi.aleworld.meusgastos.core.model.DEFAULT_CATEGORY_BACKGROUND
import com.bruthi.aleworld.meusgastos.core.model.PaymentMethod
import com.bruthi.aleworld.meusgastos.core.model.contrastingContentColor
import com.bruthi.aleworld.meusgastos.core.model.parseHexColor
import com.bruthi.aleworld.meusgastos.core.model.toHexColor
import com.bruthi.aleworld.meusgastos.core.network.dto.RemotePaymentMethod

fun PaymentMethodEntity.toDomain(): PaymentMethod = PaymentMethod(
    name = name,
    backgroundColor = backgroundColor,
    contentColor = contentColor,
    acceptsReimbursement = acceptsReimbursement,
    hidesReimbursement = hidesReimbursement,
)

fun PaymentMethod.toEntity(position: Int): PaymentMethodEntity = PaymentMethodEntity(
    name = name,
    backgroundColor = backgroundColor,
    contentColor = contentColor,
    acceptsReimbursement = acceptsReimbursement,
    hidesReimbursement = hidesReimbursement,
    position = position,
)

fun PaymentMethod.toRemote(): RemotePaymentMethod = RemotePaymentMethod(
    name = name,
    background = backgroundColor.toHexColor(),
    fontColor = contentColor.toHexColor(),
    acceptsReimbursement = acceptsReimbursement,
    hidesReimbursement = hidesReimbursement,
)

/**
 * Formas vindas da planilha, na ordem dela, prontas para o Room. Nomes vazios e repetidos
 * (sem diferenciar maiúsculas) são ignorados; cor inválida ou ausente vira o fundo padrão
 * e a letra de maior contraste.
 */
fun List<RemotePaymentMethod>.toPaymentMethodEntities(): List<PaymentMethodEntity> {
    val seen = mutableSetOf<String>()
    return mapNotNull { remote ->
        val name = remote.name?.trim().orEmpty()
        if (name.isEmpty() || !seen.add(name.lowercase())) return@mapNotNull null
        val background = parseHexColor(remote.background) ?: DEFAULT_CATEGORY_BACKGROUND
        PaymentMethod(
            name = name,
            backgroundColor = background,
            contentColor = parseHexColor(remote.fontColor) ?: contrastingContentColor(background),
            acceptsReimbursement = remote.acceptsReimbursement == true,
            hidesReimbursement = remote.hidesReimbursement == true,
        )
    }.mapIndexed { position, method -> method.toEntity(position) }
}

/** Formas indexadas pelo nome em minúsculas, para [ExpenseEntity.toDomain]. */
fun List<PaymentMethod>.paymentMethodsByLowercaseName(): Map<String, PaymentMethod> =
    associateBy { it.name.lowercase() }
