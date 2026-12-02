package cz.utb.meteodenik.data.local

import androidx.room.Embedded
import androidx.room.Relation

// Výsledek relačního dotazu 1:N – město a všechna jeho měření.
data class MestoSMerenimi(
    @Embedded val mesto: MestoEntity,
    @Relation(parentColumn = "id", entityColumn = "mesto_id")
    val zaznamy: List<ZaznamEntity>
)
