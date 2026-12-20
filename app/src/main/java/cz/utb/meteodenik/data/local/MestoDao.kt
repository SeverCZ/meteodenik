package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    // Flow: Room vyšle nový seznam pokaždé, když se změní tabulka mesta nebo zaznamy.
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    @Query("SELECT * FROM mesta WHERE id = :id")
    fun sledujMesto(id: Int): Flow<MestoEntity?>

    @Query("SELECT * FROM mesta")
    suspend fun vsechnaMesta(): List<MestoEntity>

    @Query("SELECT COUNT(*) FROM mesta")
    suspend fun pocetMest(): Int

    @Upsert
    suspend fun ulozMesto(mesto: MestoEntity): Long

    // Stejné měření (mesto_id + cas) už v tabulce je → nic se nestane.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozZaznam(zaznam: ZaznamEntity): Long
}
