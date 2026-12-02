package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.PolohaKarta
import cz.utb.meteodenik.ui.VizitkaKarta

@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        if (stav.nacitaSe) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (stav.chyba != null) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = stringResource(
                        stav.chyba.textProUzivatele()
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onZkusitZnovu,
                    enabled = !stav.nacitaSe
                ) {
                    Text(
                        stringResource(
                            R.string.akce_zkusit_znovu
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Zachovaná vizitka ze cvičení 7.1.
            item(key = "vizitka") {

                VizitkaKarta(
                    jmeno = stringResource(
                        R.string.vizitka_jmeno
                    ),
                    obor = stringResource(
                        R.string.vizitka_obor
                    ),
                    email = stringResource(
                        R.string.vizitka_email
                    )
                )
            }

            // Zachovaná poloha z lekce 06.
            item(key = "poloha") {
                PolohaKarta(
                    onPolohaPovolena = {}
                )
            }

            // Zachovaný počet měst ze cvičení 7.2.
            item(key = "pocet") {

                Text(
                    text = pluralStringResource(
                        R.plurals.mesta_pocet,
                        stav.mesta.size,
                        stav.mesta.size
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(
                items = stav.mesta,
                key = { it.mesto.id }
            ) { radek ->

                MestoKarta(
                    radek = radek,
                    vybrane =
                        radek.mesto.id == stav.vybraneMestoId,
                    modifier = Modifier.clickable {
                        onMestoKliknuto(radek.mesto.id)
                    }
                )
            }
        }
    }
}
