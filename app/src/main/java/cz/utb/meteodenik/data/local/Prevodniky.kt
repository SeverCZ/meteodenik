package cz.utb.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

// SQLite neumí LocalDateTime – ukládáme ISO text (2026-12-02T14:15), který se dobře řadí.
class Prevodniky {
    @TypeConverter
    fun zCasu(cas: LocalDateTime?): String? = cas?.toString()

    @TypeConverter
    fun naCas(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}
