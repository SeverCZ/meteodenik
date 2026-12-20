package cz.utb.meteodenik.di

import cz.utb.meteodenik.prace.Planovac
import cz.utb.meteodenik.prace.WorkManagerPlanovac
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Lekce 09: kdo chce Planovac, dostane implementaci nad WorkManagerem.
@Module
@InstallIn(SingletonComponent::class)
abstract class PraceModul {

    @Binds
    abstract fun planovac(impl: WorkManagerPlanovac): Planovac
}
