package com.bruthi.aleworld.meusgastos.core.data.domain.repository

import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangeLoginResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.ChangePasswordResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SetupCredentialsResult
import com.bruthi.aleworld.meusgastos.core.data.domain.model.SignInResult
import com.bruthi.aleworld.meusgastos.core.model.Credentials
import kotlinx.coroutines.flow.Flow

/** Login e senha de acesso à planilha, guardados no Room. */
interface CredentialsRepository {

    /** Credenciais salvas; strings vazias enquanto nada tiver sido configurado. */
    val credentials: Flow<Credentials>

    /** A senha salva (vazia se ainda não configurada), usada como token nas requisições. */
    suspend fun currentPassword(): String

    /**
     * Troca o login primeiro na planilha (célula A2 da aba "Configurações") e, só se der
     * certo, no celular. Sem senha salva no celular, só salva no celular.
     */
    suspend fun updateLogin(login: String): ChangeLoginResult

    /**
     * Configuração inicial: cria a aba "Configurações" na planilha com [login] e
     * [password] e, se der certo, salva os dois no celular. Se a aba já existir, não
     * altera a planilha: com o mesmo login e senha, salva os dois no celular e devolve
     * [SetupCredentialsResult.SignedIn]; com outros, devolve
     * [SetupCredentialsResult.AlreadyConfigured].
     */
    suspend fun setupCredentials(login: String, password: String): SetupCredentialsResult

    /**
     * Para quando não há senha salva no celular: confere [login] e [password] com os da aba
     * "Configurações" e, se conferirem, salva os dois no celular. Não altera a planilha.
     */
    suspend fun signIn(login: String, password: String): SignInResult

    /**
     * Troca a senha primeiro na planilha (célula B2 da aba "Configurações") e, só se der
     * certo, no celular. Quem confere a senha atual é a própria planilha.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): ChangePasswordResult

    /**
     * Para quando não há senha salva no celular: confere se [password] é a senha da célula
     * B2 e, se for, salva no celular. Não altera a planilha.
     */
    suspend fun useExistingPassword(password: String): ChangePasswordResult
}
