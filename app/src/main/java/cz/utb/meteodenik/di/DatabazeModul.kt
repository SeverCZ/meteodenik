package cz.utb.meteodenik.di

import android.content.Context
import androidx.room.Room
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MeteoDatabaze
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    @Provides
    @Singleton
    fun databaze(@ApplicationContext context: Context): MeteoDatabaze =
        Room.databaseBuilder(context, MeteoDatabaze::class.java, MeteoDatabaze.NAZEV).build()

    @Provides
    fun mestoDao(databaze: MeteoDatabaze): MestoDao = databaze.mestoDao()
}
