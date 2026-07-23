package com.bruthi.aleworld.meusgastos.data.remote.dto

data class AppendValuesRequest(
    val range: String,
    val majorDimension: String = "ROWS",
    val values: List<List<String>>,
)

data class AppendValuesResponse(
    val spreadsheetId: String? = null,
    val tableRange: String? = null,
)
