package com.bruthi.aleworld.meusgastos.core.network

import com.bruthi.aleworld.meusgastos.core.network.dto.FetchExpensesResponse
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Web App do Google Apps Script vinculado à planilha (ver `apps-script/Code.gs` na raiz
 * do projeto). O Apps Script sempre responde HTTP 200 em execuções normais - sucesso ou
 * falha de negócio (ex.: token inválido) vêm no corpo (campo `ok`).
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
}
