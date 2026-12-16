package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.prace.Planovac

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {

    val stav by viewModel.uiState
        .collectAsStateWithLifecycle()

    val context = LocalContext.current


    val workManager = remember(context) {
        WorkManager.getInstance(context)
    }

    val historieFlow = remember(workManager) {
        workManager.getWorkInfosForUniqueWorkFlow(
            Planovac.JMENO_HISTORIE_AKTUALIZACE
        )
    }

    val ulohyHistorie by historieFlow
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val historieUloha =
        ulohyHistorie.firstOrNull {
            !it.state.isFinished
        } ?: ulohyHistorie.firstOrNull()

    val stavHistorie =
        historieUloha?.state?.name
            ?: stringResource(
                R.string.historie_nenaplanovano
            )

    Scaffold { insety ->

        Column(
            modifier = Modifier.padding(insety)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = stringResource(
                        R.string.mesta_titulek
                    ),
                    style =
                        MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = viewModel::prepniJednotku
                ) {

                    val symbol =
                        if (
                            stav.jednotka ==
                            JednotkaTeploty.CELSIUS
                        ) {
                            "°C"
                        } else {
                            "°F"
                        }

                    Text(text = symbol)
                }

                TextButton(
                    onClick = {
                        viewModel.obnov(vynutit = true)
                    },
                    enabled = !stav.nacitaSe
                ) {
                    Text(
                        stringResource(R.string.akce_obnovit)
                    )
                }
            }

            Button(
                onClick = {
                    Planovac.naplanujDenniAktualizaci(
                        context
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    stringResource(
                        R.string.akce_naplanovat_aktualizaci
                    )
                )
            }

            Button(
                onClick = {
                    Planovac.aktualizujHned(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    stringResource(
                        R.string.akce_aktualizovat_hned
                    )
                )
            }

            // Cvičení 9.1

            HistorieSekce()

            // Cvičení 9.2

            Button(
                onClick = {
                    Planovac.naplanujHistorii(
                        context = context,
                        nazevMesta = "Zlín"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    stringResource(
                        R.string.akce_naplanovat_historii
                    )
                )
            }

            Text(
                text = stringResource(
                    R.string.historie_stav_ulohy,
                    stavHistorie
                ),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                style = MaterialTheme.typography.bodyMedium
            )

            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = {
                    viewModel.obnov(vynutit = true)
                },
                onMestoKliknuto = onMestoKliknuto
            )
        }
    }
}
