package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R

// Zatím jen jeden Text a jeden Button – plnou obrazovku detailu doplní cvičení 8.2.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val mesto = stav.mesto

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(
                text = when {
                    mesto == null -> stringResource(R.string.mesto_nezname)
                    mesto.teplotaC == null -> "${mesto.nazev}: " +
                        stringResource(R.string.mesto_teplota_neznama)
                    else -> stringResource(R.string.detail_souhrn, mesto.nazev, mesto.teplotaC)
                }
            )
            Button(onClick = onZpet) {
                Text(text = stringResource(R.string.zpet))
            }
        }
    }
}
