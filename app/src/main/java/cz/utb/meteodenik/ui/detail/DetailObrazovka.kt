package cz.utb.meteodenik.ui.detail

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val context = LocalContext.current

    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    DetailObsah(
        stav = stav,
        onZpet = onZpet,

        onSdilet = { mesto ->

            val teplota = mesto.teplotaC

            val sdilenyText = if (teplota != null) {
                context.getString(
                    R.string.sdileny_text,
                    mesto.nazev,
                    teplota
                )
            } else {
                context.getString(
                    R.string.sdileny_text_bez_teploty,
                    mesto.nazev
                )
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"

                putExtra(
                    Intent.EXTRA_TEXT,
                    sdilenyText
                )
            }

            val chooser = Intent.createChooser(
                intent,
                context.getString(R.string.sdilet_zaznam)
            )

            context.startActivity(chooser)
        }
    )
}

@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    onSdilet: (Mesto) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            val mesto = stav.mesto

            if (mesto != null) {

                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.headlineMedium
                )

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        val teplota = mesto.teplotaC

                        Text(
                            text = if (teplota != null) {
                                stringResource(
                                    R.string.mesto_teplota,
                                    teplota
                                )
                            } else {
                                stringResource(
                                    R.string.mesto_teplota_neznama
                                )
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                Button(
                    onClick = { onSdilet(mesto) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.sdilet_zaznam)
                    )
                }

            } else {

                Text(
                    text = stringResource(
                        R.string.detail_mesto_nenalezeno
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Button(
                onClick = onZpet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.detail_zpet)
                )
            }
        }
    }
}

@Preview(
    name = "Detail – světlý",
    showBackground = true
)
@Preview(
    name = "Detail – tmavý",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DetailPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(2, "Brno", 23.1)
            ),
            onZpet = {},
            onSdilet = {}
        )
    }
}

@Preview(
    name = "Detail – město nenalezeno",
    showBackground = true
)
@Composable
private fun DetailNenalezenoPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(),
            onZpet = {},
            onSdilet = {}
        )
    }
}
