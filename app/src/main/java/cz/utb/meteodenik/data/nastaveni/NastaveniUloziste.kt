package cz.utb.meteodenik.data.nastaveni

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

enum class Jednotka { CELSIUS, FAHRENHEIT }

// Rozhraní kvůli testům – ViewModel nezná DataStore, jen tohle.
interface Nastaveni {
    val jednotka: Flow<Jednotka>
    suspend fun nastavJednotku(jednotka: Jednotka)
}

// Delegát smí v projektu existovat jen jednou (jinak dvě instance nad stejným souborem = pád).
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nastaveni")

@Singleton
class NastaveniUloziste @Inject constructor(
    @param:ApplicationContext private val context: Context
) : Nastaveni {

    private val klicJednotka = stringPreferencesKey("jednotka")

    override val jednotka: Flow<Jednotka> = context.dataStore.data.map { prefs ->
        prefs[klicJednotka]
            ?.let { ulozena -> Jednotka.entries.firstOrNull { it.name == ulozena } }
            ?: Jednotka.CELSIUS
    }

    override suspend fun nastavJednotku(jednotka: Jednotka) {
        context.dataStore.edit { prefs -> prefs[klicJednotka] = jednotka.name }
    }
}
