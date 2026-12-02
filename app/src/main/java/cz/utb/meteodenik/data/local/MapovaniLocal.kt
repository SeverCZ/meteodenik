package cz.utb.meteodenik.data.local

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto

internal fun MestoEntity.toDomain(): Mesto =
    Mesto(id = id, nazev = nazev, sirka = sirka, delka = delka)

internal fun NalezeneMesto.toEntity(): MestoEntity =
    MestoEntity(nazev = nazev, sirka = sirka, delka = delka)

internal fun ZaznamEntity.toDomain(): MeteoZaznam = MeteoZaznam(
    cas = cas,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    stav = stav
)

internal fun MeteoZaznam.toEntity(mestoId: Int): ZaznamEntity = ZaznamEntity(
    mestoId = mestoId,
    cas = cas,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    stav = stav
)

// Na seznamu ukazujeme nejnovější měření.
internal fun MestoSMerenimi.toDomain(): MestoSPocasim = MestoSPocasim(
    mesto = mesto.toDomain(),
    pocasi = zaznamy.maxByOrNull { it.cas }?.toDomain()
)
