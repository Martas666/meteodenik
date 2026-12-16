package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun HistorieSekce(
    viewModel: HistorieViewModel = hiltViewModel()
) {

    val stav by viewModel.uiState
        .collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Button(
            onClick = viewModel::nactiHistorii,
            enabled = !stav.nacitaSe,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(R.string.akce_nacist_historii)
            )
        }

        if (stav.nacitaSe) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        stav.chyba?.let { chyba ->

            val popisChyby = when (chyba) {

                "Historie není k dispozici" ->
                    stringResource(R.string.historie_nedostupna)

                "Neznámá chyba" ->
                    stringResource(R.string.historie_neznama_chyba)

                else -> chyba
            }

            Text(
                text = stringResource(
                    R.string.historie_chyba,
                    popisChyby
                ),
                color = MaterialTheme.colorScheme.error
            )
        }

        if (stav.hodnoty.isNotEmpty()) {

            val hodnoty = stav.hodnoty.map { teplota ->

                stringResource(
                    R.string.teplota_format,
                    teplota
                )
            }

            Text(
                text = hodnoty.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
