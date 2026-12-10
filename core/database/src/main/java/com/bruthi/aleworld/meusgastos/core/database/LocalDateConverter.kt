package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Grava [LocalDate] como texto no formato "yyyy-MM-dd" (ex.: "2026-12-10"). Nesse formato a
 * ordem do texto é a mesma das datas, então ORDER BY e BETWEEN continuam funcionando, e o
 * mês sai direto com `substr(date, 1, 7)`.
 */
class LocalDateConverter {

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.format(DateTimeFormatter.ISO_LOCAL_DATE)

    @TypeConverter
    fun toLocalDate(text: String?): LocalDate? =
        text?.let { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }
}
