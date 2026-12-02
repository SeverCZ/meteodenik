package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first: jediný zdroj pravdy je databáze.
 * - sleduj() čte jen z Room (funguje i bez sítě),
 * - obnov() stáhne data ze sítě a zapíše je do Room; Flow se pak aktualizuje sám.
 */
interface MeteoRepository {
    fun sleduj(): Flow<List<MestoSPocasim>>
    fun sledujMesto(id: Int): Flow<Mesto?>

    /** Vrací null při úspěchu, jinak důvod (prvního) selhání. Data nevrací – ta tečou přes sleduj(). */
    suspend fun obnov(): DuvodSelhani?

    suspend fun pridejMesto(nalezene: NalezeneMesto)
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
