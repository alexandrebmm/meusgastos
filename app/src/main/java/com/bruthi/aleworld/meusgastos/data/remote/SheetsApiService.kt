package com.bruthi.aleworld.meusgastos.data.remote

import com.bruthi.aleworld.meusgastos.data.remote.dto.AppendValuesRequest
import com.bruthi.aleworld.meusgastos.data.remote.dto.AppendValuesResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Subconjunto da Google Sheets API v4 usado para anexar linhas na planilha.
 * https://developers.google.com/sheets/api/reference/rest/v4/spreadsheets.values/append
 */
interface SheetsApiService {

    @POST("v4/spreadsheets/{spreadsheetId}/values/{range}:append")
    suspend fun appendValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Body body: AppendValuesRequest,
        @Query("valueInputOption") valueInputOption: String = "USER_ENTERED",
        @Query("insertDataOption") insertDataOption: String = "INSERT_ROWS",
    ): AppendValuesResponse

    companion object {
        const val BASE_URL = "https://sheets.googleapis.com/"
    }
}
