package cz.utb.meteodenik.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mesta")
data class MestoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nazev: String,
    val sirka: Double,
    val delka: Double
)
