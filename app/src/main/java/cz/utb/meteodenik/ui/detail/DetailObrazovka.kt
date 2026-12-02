package cz.utb.meteodenik.ui.detail

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.textProUzivatele
import cz.utb.meteodenik.ui.textProUzivatele
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {

    val context = LocalContext.current

    val stav by viewModel.uiState
        .collectAsStateWithLifecycle()

    val mesto = stav.mesto
    val pocasi = stav.pocasi

    // Texty získáváme při kompozici,
    // aby reagovaly na změnu jazyka aplikace.
    val sdilenyText = when {

        mesto == null -> ""

        pocasi != null -> stringResource(
            R.string.sdileny_text,
            mesto.nazev,
            pocasi.teplotaC
        )

        else -> stringResource(
            R.string.sdileny_text_bez_teploty,
            mesto.nazev
        )
    }

    val titulekSdileni =
        stringResource(R.string.sdilet_zaznam)

    DetailObsah(
        stav = stav,
        onZpet = onZpet,

        onSdilet = {

            val intent = Intent(
                Intent.ACTION_SEND
            ).apply {

                type = "text/plain"

                putExtra(
                    Intent.EXTRA_TEXT,
                    sdilenyText
                )
            }

            val chooser = Intent.createChooser(
                intent,
                titulekSdileni
            )

            context.startActivity(chooser)
        }
    )
}

@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    onSdilet: () -> Unit,
    modifier: Modifier = Modifier
) {

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            val mesto = stav.mesto

            if (mesto != null) {

                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.headlineMedium
                )

                if (stav.nacitaSe) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val pocasi = stav.pocasi

                if (pocasi != null) {

                    PocasiKarta(pocasi = pocasi)

                } else if (!stav.nacitaSe) {

                    Text(
                        text = stringResource(
                            R.string.mesto_teplota_neznama
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                val chyba = stav.chyba

                if (chyba != null) {

                    Text(
                        text = stringResource(
                            chyba.textProUzivatele()
                        ),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = onSdilet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(R.string.sdilet_zaznam)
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
                    stringResource(R.string.detail_zpet)
                )
            }
        }
    }
}

@Composable
private fun PocasiKarta(
    pocasi: MeteoZaznam,
    modifier: Modifier = Modifier
) {

    val locale = LocalConfiguration.current.locales[0]

    val formatovacCasu =
        DateTimeFormatter
            .ofLocalizedDateTime(FormatStyle.SHORT)
            .withLocale(locale)

    val cas = pocasi.cas.format(formatovacCasu)

    Card(
        modifier = modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Teplota
            Text(
                text = stringResource(
                    R.string.teplota_format,
                    pocasi.teplotaC
                ),
                style = MaterialTheme.typography.headlineLarge
            )

            // Textový popis počasí
            Text(
                text = stringResource(
                    pocasi.stav.textProUzivatele()
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            // Relativní vlhkost
            Text(
                text = stringResource(
                    R.string.pocasi_vlhkost,
                    pocasi.vlhkostProcent
                ),
                style = MaterialTheme.typography.bodyLarge
            )

            // Rychlost větru
            Text(
                text = stringResource(
                    R.string.pocasi_vitr,
                    pocasi.rychlostVetruKmH
                ),
                style = MaterialTheme.typography.bodyLarge
            )

            // Čas měření
            Text(
                text = stringResource(
                    R.string.pocasi_cas,
                    cas
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                mesto = Mesto(
                    id = 2,
                    nazev = "Brno",
                    sirka = 49.1951,
                    delka = 16.6068
                ),
                pocasi = MeteoZaznam(
                    cas = LocalDateTime.of(
                        2026, 12, 2, 18, 45
                    ),
                    teplotaC = -5.4,
                    vlhkostProcent = 85,
                    rychlostVetruKmH = 3.2,
                    stav = StavPocasi.POLOJASNO
                )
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
