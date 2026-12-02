package cz.utb.meteodenik.di

import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MeteoRepositoryImpl
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.data.nastaveni.NastaveniUloziste
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// @Binds: „kdo chce rozhraní, dostane tuhle implementaci“.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModul {

    @Binds
    @Singleton
    abstract fun meteoRepository(impl: MeteoRepositoryImpl): MeteoRepository

    @Binds
    @Singleton
    abstract fun nastaveni(impl: NastaveniUloziste): Nastaveni
}
