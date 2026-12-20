package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cz.utb.meteodenik.model.StavPocasi
import java.time.LocalDateTime

// Jedno měření počasí pro jedno město. Smazání města smaže i jeho záznamy (CASCADE).
@Entity(
    tableName = "zaznamy",
    foreignKeys = [
        ForeignKey(
            entity = MestoEntity::class,
            parentColumns = ["id"],
            childColumns = ["mesto_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Stejné měření (město + čas z API) uložíme jen jednou.
    indices = [Index(value = ["mesto_id", "cas"], unique = true)]
)
data class ZaznamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "mesto_id") val mestoId: Int,
    val cas: LocalDateTime,
    @ColumnInfo(name = "teplota_c") val teplotaC: Double,
    @ColumnInfo(name = "vlhkost_procent") val vlhkostProcent: Int,
    @ColumnInfo(name = "rychlost_vetru_kmh") val rychlostVetruKmH: Double,
    val stav: StavPocasi
)
