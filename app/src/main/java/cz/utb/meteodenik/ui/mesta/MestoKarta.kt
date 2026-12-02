package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.textProUzivatele

@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    modifier: Modifier = Modifier,
    vybrane: Boolean = false
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        border = if (vybrane) {
            BorderStroke(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            null
        }
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = radek.mesto.nazev,
                style = MaterialTheme.typography.titleMedium
            )

            val pocasi = radek.pocasi

            val popis = if (pocasi != null) {

                val teplota = stringResource(
                    R.string.teplota_format,
                    pocasi.teplotaC
                )

                val stavPocasi = stringResource(
                    pocasi.stav.textProUzivatele()
                )

                stringResource(
                    R.string.pocasi_teplota_stav,
                    teplota,
                    stavPocasi
                )

            } else {

                stringResource(R.string.teplota_chybi)
            }

            Text(
                text = popis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
