package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Dočasný seznam sledovaných měst v paměti (v lekci 12 ho nahradí Room).
 * Teploty už tu nejsou – načítá je MeteoRepository ze sítě.
 */
object MestaZdroj {

    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6707),
            Mesto(id = 2, nazev = "Brno", sirka = 49.1952, delka = 16.6080),
            Mesto(id = 3, nazev = "Ostrava", sirka = 49.8347, delka = 18.2820)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    fun pridej(nalezene: NalezeneMesto) {
        _mesta.update { seznam ->
            val noveId = (seznam.maxOfOrNull { mesto -> mesto.id } ?: 0) + 1
            seznam + Mesto(
                id = noveId,
                nazev = nalezene.nazev,
                sirka = nalezene.sirka,
                delka = nalezene.delka
            )
        }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { mesto -> mesto.id == id }
}
