package cz.utb.meteodenik

import cz.utb.meteodenik.prace.Planovac

class FakePlanovac : Planovac {
    var jednou = 0
    var pravidelne = false

    override fun aktualizujJednou() { jednou++ }
    override fun naplanujPravidelne() { pravidelne = true }
    override fun zrusPravidelne() { pravidelne = false }
}
