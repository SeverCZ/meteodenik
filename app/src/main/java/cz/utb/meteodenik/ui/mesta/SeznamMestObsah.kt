package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.Jednotka
import cz.utb.meteodenik.model.MestoSPocasim

// Bezstavový obsah: dostane hotový stav a lambdy, ViewModel nezná.
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (stav.nacitaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        stav.chyba?.let { duvod ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(duvod.textProUzivatele()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onZkusitZnovu) {
                    Text(text = stringResource(R.string.akce_zkusit_znovu))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = stav.mesta, key = { radek -> radek.mesto.id }) { radek ->
                MestoKarta(
                    radek = radek,
                    jednotka = stav.jednotka,
                    modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                )
            }
        }
    }
}

@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    jednotka: Jednotka,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = radek.mesto.nazev,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Teplota(teplotaC = radek.pocasi?.teplotaC, jednotka = jednotka)
        }
    }
}

// Převod jen pro zobrazení – v DB i v modelu je teplota vždy ve °C.
@Composable
fun Teplota(
    teplotaC: Double?,
    jednotka: Jednotka,
    modifier: Modifier = Modifier
) {
    val text = if (teplotaC == null) {
        "–"
    } else {
        val (hodnota, znacka) = when (jednotka) {
            Jednotka.CELSIUS -> teplotaC to R.string.jednotka_celsius
            Jednotka.FAHRENHEIT -> (teplotaC * 9.0 / 5.0 + 32.0) to R.string.jednotka_fahrenheit
        }
        stringResource(R.string.teplota_s_jednotkou, hodnota, stringResource(znacka))
    }
    Text(text = text, style = MaterialTheme.typography.titleMedium, modifier = modifier)
}
