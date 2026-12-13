package com.bruthi.aleworld.meusgastos.core.network

import com.bruthi.aleworld.meusgastos.core.network.dto.CategoriesResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangeLoginRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.ChangePasswordRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.CloseMonthRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.CloseMonthResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.CredentialsActionResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.FetchExpensesResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.GetCategoriesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.GetMonthSheetsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.GetMonthTotalRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.GetPaymentMethodsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.MonthSheetsResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.MonthTotalResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.PaymentMethodsResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.SetCategoriesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SetPaymentMethodsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SettleReimbursementRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SettleReimbursementResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.SetupCredentialsRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SignInRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.UpdateExpensesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.UpdateExpensesResponse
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
 * Em todas as chamadas (exceto [setupCredentials] e [signIn]), o `token` é a senha da célula B2 da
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

    /** Troca a senha da célula B2. O token enviado é a senha atual. */
    @POST("exec")
    suspend fun changePassword(@Body body: ChangePasswordRequest): CredentialsActionResponse

    /** Preenche Preço e Forma de uma linha de ressarcimento já enviada à planilha. */
    @POST("exec")
    suspend fun settleReimbursement(@Body body: SettleReimbursementRequest): SettleReimbursementResponse

    /** Troca o login da célula A2. O token enviado é a senha da B2. */
    @POST("exec")
    suspend fun changeLogin(@Body body: ChangeLoginRequest): CredentialsActionResponse

    /** Cria a aba "Configurações" com login e senha, se ela ainda não existir. */
    @POST("exec")
    suspend fun setupCredentials(@Body body: SetupCredentialsRequest): CredentialsActionResponse

    /** Confere se login e senha são os da aba "Configurações" (A2 e B2), sem alterar nada. */
    @POST("exec")
    suspend fun signIn(@Body body: SignInRequest): CredentialsActionResponse

    /** Confere se o token é a senha da célula B2, sem alterar nada. */
    @POST("exec")
    suspend fun verifyPassword(@Body body: VerifyPasswordRequest): CredentialsActionResponse

    /** Lê as Áreas da coluna C da aba "Configurações". */
    @POST("exec")
    suspend fun getCategories(@Body body: GetCategoriesRequest): CategoriesResponse

    /**
     * Substitui as Áreas da coluna C e atualiza a lista suspensa e as cores da coluna Área
     * nas abas da planilha.
     */
    @POST("exec")
    suspend fun setCategories(@Body body: SetCategoriesRequest): CategoriesResponse

    /** Lê as Formas das colunas F a J da aba "Configurações". */
    @POST("exec")
    suspend fun getPaymentMethods(@Body body: GetPaymentMethodsRequest): PaymentMethodsResponse

    /**
     * Substitui as Formas das colunas F a J e atualiza a lista suspensa e as cores da coluna
     * Forma nas abas da planilha.
     */
    @POST("exec")
    suspend fun setPaymentMethods(@Body body: SetPaymentMethodsRequest): PaymentMethodsResponse

    /** Lista os nomes das abas dos meses da planilha. */
    @POST("exec")
    suspend fun getMonthSheets(@Body body: GetMonthSheetsRequest): MonthSheetsResponse

    /** Lê só o total (célula B1) de uma aba de mês, sem trazer os gastos. */
    @POST("exec")
    suspend fun getMonthTotal(@Body body: GetMonthTotalRequest): MonthTotalResponse

    /** Finaliza o mês: acrescenta a linha "encerrado" no fim da aba. */
    @POST("exec")
    suspend fun closeMonth(@Body body: CloseMonthRequest): CloseMonthResponse

    /** Grava as edições de gastos, achando cada linha pelo ID (coluna H). */
    @POST("exec")
    suspend fun updateExpenses(@Body body: UpdateExpensesRequest): UpdateExpensesResponse
}
