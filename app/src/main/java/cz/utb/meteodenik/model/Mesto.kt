package cz.utb.meteodenik.model

// Od lekce 11 město nese souřadnice; teplotu dodává API (MeteoZaznam).
data class Mesto(
    val id: Int,
    val nazev: String,
    val sirka: Double,
    val delka: Double
)
