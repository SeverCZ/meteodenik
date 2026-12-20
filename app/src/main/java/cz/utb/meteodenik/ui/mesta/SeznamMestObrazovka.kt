package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.data.nastaveni.Jednotka
import cz.utb.meteodenik.R

// Stavová obálka: jediná funkce, která zná ViewModel.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    // Přepínač jednotky: ukazuje, na co se přepne.
                    TextButton(onClick = viewModel::prepniJednotku) {
                        Text(
                            text = stringResource(
                                when (stav.jednotka) {
                                    Jednotka.CELSIUS -> R.string.prepnout_na_fahrenheit
                                    Jednotka.FAHRENHEIT -> R.string.prepnout_na_celsius
                                }
                            )
                        )
                    }
                    TextButton(onClick = viewModel::obnovPocasi) {
                        Text(text = stringResource(R.string.akce_obnovit))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Lekce 09 – WorkManager: práce, která přežije i zavření aplikace.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::aktualizujNaPozadi,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.akce_na_pozadi), textAlign = TextAlign.Center)
                }
                OutlinedButton(
                    onClick = viewModel::naplanujPravidelne,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.akce_planovat), textAlign = TextAlign.Center)
                }
            }
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = viewModel::obnovPocasi,
                onMestoKliknuto = onMestoKliknuto,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
