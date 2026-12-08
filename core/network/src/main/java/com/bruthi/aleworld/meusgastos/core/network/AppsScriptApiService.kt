package com.bruthi.aleworld.meusgastos.core.network

import com.bruthi.aleworld.meusgastos.core.network.dto.ChangeLoginRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangePasswordRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.CredentialsActionResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.FetchExpensesResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SettleReimbursementRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SettleReimbursementResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.SetupCredentialsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.VerifyPasswordRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Web App do Google Apps Script vinculado à planilha (ver `apps-script/Code.gs` na raiz
 * do projeto). O Apps Script sempre responde HTTP 200 em execuções normais - sucesso ou
 * falha de negócio (ex.: token inválido) vêm no corpo (campo `ok`).
 *
 * Em todas as chamadas (exceto [setupCredentials]), o `token` é a senha da célula B3 da
 * aba "Configurações".
 */
interface AppsScriptApiService {

    @POST("exec")
    suspend fun submitExpenses(@Body body: SubmitExpensesRequest): SubmitExpensesResponse

    /**
     * Lê os gastos de uma aba da planilha.
     * @param month nome da aba no formato MMMM/yyyy, em pt-BR (ex.: "novembro/2026").
     */
    @GET("exec")
    suspend fun fetchExpenses(
        @Query("token") token: String,
        @Query("month") month: String,
    ): FetchExpensesResponse

    /** Troca a senha da célula B3. O token enviado é a senha atual. */
    @POST("exec")
    suspend fun changePassword(@Body body: ChangePasswordRequest): CredentialsActionResponse

    /** Preenche Preço e Forma de uma linha de ressarcimento já enviada à planilha. */
    @POST("exec")
    suspend fun settleReimbursement(@Body body: SettleReimbursementRequest): SettleReimbursementResponse

    /** Troca o login da célula B2. O token enviado é a senha da B3. */
    @POST("exec")
    suspend fun changeLogin(@Body body: ChangeLoginRequest): CredentialsActionResponse

    /** Cria a aba "Configurações" com login e senha, se ela ainda não existir. */
    @POST("exec")
    suspend fun setupCredentials(@Body body: SetupCredentialsRequest): CredentialsActionResponse

    /** Confere se o token é a senha da célula B3, sem alterar nada. */
    @POST("exec")
    suspend fun verifyPassword(@Body body: VerifyPasswordRequest): CredentialsActionResponse
}
