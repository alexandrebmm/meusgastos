package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.Credentials
import kotlinx.coroutines.flow.Flow

/** Login e senha de acesso à planilha, guardados no Room. */
interface CredentialsRepository {

    val credentials: Flow<Credentials>

    /** A senha atual, usada como token em todas as requisições ao Apps Script. */
    suspend fun currentPassword(): String

    suspend fun updateLogin(login: String)

    /**
     * Troca a senha primeiro na planilha (célula B3 da aba "Configurações") e, só se der
     * certo, no celular. Quem confere a senha atual é a própria planilha.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): ChangePasswordResult
}
