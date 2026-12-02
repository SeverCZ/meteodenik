package cz.utb.meteodenik.model

// Přesunuto z ui/mesta: používá ho Repository i UI.
data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null        // null = zatím žádný uložený záznam
)
