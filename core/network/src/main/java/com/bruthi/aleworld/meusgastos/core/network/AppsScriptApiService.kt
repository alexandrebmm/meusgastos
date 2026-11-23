package com.bruthi.aleworld.meusgastos.core.network

import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesRequest
import com.bruthi.aleworld.meusgastos.core.network.dto.SubmitExpensesResponse
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Web App do Google Apps Script vinculado à planilha (ver `apps-script/Code.gs` na raiz
 * do projeto). O Apps Script sempre responde HTTP 200 em execuções normais - sucesso ou
 * falha de negócio (ex.: token inválido) vêm no corpo (`SubmitExpensesResponse.ok`).
 */
interface AppsScriptApiService {

    @POST("exec")
    suspend fun submitExpenses(@Body body: SubmitExpensesRequest): SubmitExpensesResponse
}
