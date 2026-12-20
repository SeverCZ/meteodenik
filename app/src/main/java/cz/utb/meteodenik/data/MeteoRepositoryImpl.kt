package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.toDomain
import cz.utb.meteodenik.data.local.toEntity
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi
) : MeteoRepository {

    override fun sleduj(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { seznam -> seznam.map { it.toDomain() } }

    override fun sledujMesto(id: Int): Flow<Mesto?> =
        dao.sledujMesto(id).map { it?.toDomain() }

    override suspend fun obnov(): DuvodSelhani? {
        // Room i Retrofit suspend funkce jsou main-safe: samy přepnou na svůj pool vláken.
        // Kdybychom tu volali Thread.sleep()/blokující I/O, museli bychom obalit withContext(Dispatchers.IO).
        Log.d("Vlakna", "Repository.obnov() běží na: ${Thread.currentThread().name}")
        // DOČASNĚ: dokud nemáme obrazovku hledání, ať prázdná DB není prázdná obrazovka.
        if (dao.pocetMest() == 0) {
            dao.ulozMesto(MestoEntity(nazev = "Zlín", sirka = 49.2265, delka = 17.6707))
        }

        var prvniChyba: DuvodSelhani? = null
        for (mesto in dao.vsechnaMesta()) {
            val vysledek = bezpecneVolani {
                meteoApi.aktualniPocasi(sirka = mesto.sirka, delka = mesto.delka).toDomain()
            }
            when (vysledek) {
                is VysledekSite.Uspech -> dao.vlozZaznam(vysledek.data.toEntity(mesto.id))
                is VysledekSite.Selhani -> if (prvniChyba == null) prvniChyba = vysledek.duvod
            }
        }
        return prvniChyba
    }

    override suspend fun pridejMesto(nalezene: NalezeneMesto) {
        dao.ulozMesto(nalezene.toEntity())
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani {
            geoApi.najdiMesta(nazev = dotaz).results.map { it.toDomain() }
        }
}
