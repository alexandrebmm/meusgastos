package com.bruthi.aleworld.meusgastos.core.data.repository

import com.bruthi.aleworld.meusgastos.core.model.Credentials
import kotlinx.coroutines.flow.Flow

/** Login e senha de acesso à planilha, guardados no Room. */
interface CredentialsRepository {

    val credentials: Flow<Credentials>

    suspend fun updateLogin(login: String)

    /**
     * Troca a senha só se [currentPassword] for igual à senha guardada.
     * @return true se trocou; false se a senha atual estiver errada.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean
}
