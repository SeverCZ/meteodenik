package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.Jednotka
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.prace.Planovac
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni,
    private val planovac: Planovac
) : ViewModel() {

    private val _uiState = MutableStateFlow(MestaUiState())
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        // Data z Room + jednotka z DataStore → jeden stav. Při každé změně DB se seznam překreslí sám.
        viewModelScope.launch {
            combine(repository.sleduj(), nastaveni.jednotka) { mesta, jednotka -> mesta to jednotka }
                .collect { (mesta, jednotka) ->
                    _uiState.update { it.copy(mesta = mesta, jednotka = jednotka) }
                }
        }
        obnovPocasi()
    }

    fun obnovPocasi() {
        Log.d("Vlakna", "ViewModel.obnovPocasi() volá: ${Thread.currentThread().name}")
        viewModelScope.launch {
            Log.d("Vlakna", "viewModelScope.launch běží na: ${Thread.currentThread().name}")
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                val chyba = repository.obnov()
                _uiState.update { it.copy(chyba = chyba) }   // stará data v DB zůstávají
            } finally {
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }

    // Lekce 09 – práce na pozadí přes WorkManager (přežije zavření aplikace).
    fun aktualizujNaPozadi() = planovac.aktualizujJednou()

    fun naplanujPravidelne() = planovac.naplanujPravidelne()

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova = when (_uiState.value.jednotka) {
                Jednotka.CELSIUS -> Jednotka.FAHRENHEIT
                Jednotka.FAHRENHEIT -> Jednotka.CELSIUS
            }
            nastaveni.nastavJednotku(nova)
        }
    }
}
