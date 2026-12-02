package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.Jednotka
import cz.utb.meteodenik.model.MestoSPocasim

data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val jednotka: Jednotka = Jednotka.CELSIUS,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null        // důvod, ne hotový text – text vybere UI
)
