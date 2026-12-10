package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Grava [LocalDateTime] como texto no formato "yyyy-MM-dd HH:mm:ss.SSS" (ex.:
 * "2026-12-10 01:13:05.123"), na hora local do celular. Tamanho fixo, então a ordem do texto
 * é a mesma das datas, e é o formato que as funções de data do SQLite entendem.
 */
class LocalDateTimeConverter {

    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? = dateTime?.format(FORMATTER)

    @TypeConverter
    fun toLocalDateTime(text: String?): LocalDateTime? =
        text?.let { LocalDateTime.parse(it, FORMATTER) }

    private companion object {
        val FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
    }
}
