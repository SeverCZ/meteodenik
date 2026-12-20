package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.nastaveni.Jednotka
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Repository v paměti: žádná síť, žádná DB, test běží bez emulátoru.
class FakeMeteoRepository(
    pocatecniMesta: List<MestoSPocasim> = emptyList()
) : MeteoRepository {

    val mesta = MutableStateFlow(pocatecniMesta)

    /** Co vrátí obnov(): null = úspěch, jinak důvod selhání. */
    var vysledekObnovy: DuvodSelhani? = null
    var pocetObnov = 0
        private set

    override fun sleduj(): Flow<List<MestoSPocasim>> = mesta

    override fun sledujMesto(id: Int): Flow<Mesto?> =
        mesta.map { seznam -> seznam.firstOrNull { it.mesto.id == id }?.mesto }

    override suspend fun obnov(): DuvodSelhani? {
        pocetObnov++
        return vysledekObnovy
    }

    override suspend fun pridejMesto(nalezene: NalezeneMesto) {
        mesta.update { seznam ->
            val id = (seznam.maxOfOrNull { it.mesto.id } ?: 0) + 1
            seznam + MestoSPocasim(Mesto(id, nalezene.nazev, nalezene.sirka, nalezene.delka))
        }
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        VysledekSite.Uspech(emptyList())
}

class FakeNastaveni : Nastaveni {
    override val jednotka = MutableStateFlow(Jednotka.CELSIUS)
    override suspend fun nastavJednotku(jednotka: Jednotka) {
        this.jednotka.value = jednotka
    }
}
