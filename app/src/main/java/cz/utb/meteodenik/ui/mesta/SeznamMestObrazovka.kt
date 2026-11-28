
package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ZaznamUlozenReceiver
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.PolohaKarta
import cz.utb.meteodenik.ui.VizitkaKarta
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun MestoKarta(
    mesto: Mesto,
    onOtevrit: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    vybrane: Boolean = false
) {
    val popisAvatara = stringResource(
        R.string.mesto_avatar_popis
    )

    val popisSmazani = stringResource(
        R.string.mesto_smazat_popis,
        mesto.nazev
    )

    Card(
        onClick = onOtevrit,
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
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer
                    )
                    .semantics {
                        contentDescription =
                            "$popisAvatara: ${mesto.nazev}"
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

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
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onSmazat,
                modifier = Modifier
                    .defaultMinSize(
                        minWidth = 48.dp,
                        minHeight = 48.dp
                    )
                    .semantics {
                        contentDescription = popisSmazani
                    }
            ) {
                Text(
                    text = stringResource(R.string.mesto_smazat)
                )
            }
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = {
                Text(
                    text = stringResource(
                        R.string.mesto_pole_label
                    )
                )
            },
            isError = jeChyba,
            supportingText = if (jeChyba) {
                {
                    Text(
                        text = stringResource(
                            R.string.mesto_duplikat
                        )
                    )
                }
            } else {
                null
            },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank()
        ) {
            Text(
                text = stringResource(R.string.mesto_pridat)
            )
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    vybraneMestoId: Int?,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onZapsatZaznam: () -> Unit,
    modifier: Modifier = Modifier,
    polohaObsah: @Composable () -> Unit = {}
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // Vizitka ze cvičení 7.1.
        item(key = "vizitka") {
            VizitkaKarta(
                jmeno = stringResource(R.string.vizitka_jmeno),
                obor = stringResource(R.string.vizitka_obor),
                email = stringResource(R.string.vizitka_email)
            )
        }

        // Poloha z lekce 06.
        item(key = "poloha") {
            polohaObsah()
        }

        // Počet měst ze cvičení 7.2.
        item(key = "pocet") {
            Text(
                text = pluralStringResource(
                    R.plurals.mesta_pocet,
                    mesta.size,
                    mesta.size
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (mesta.isEmpty()) {
            item(key = "prazdno") {
                Text(
                    text = stringResource(R.string.mesta_prazdno),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
            }
        }

        items(
            items = mesta,
            key = { mesto -> mesto.id }
        ) { mesto ->

            MestoKarta(
                mesto = mesto,
                vybrane = mesto.id == vybraneMestoId,
                onOtevrit = {
                    onMestoKliknuto(mesto.id)
                },
                onSmazat = {
                    onSmazatMesto(mesto.id)
                }
            )
        }

        // BroadcastReceiver z lekce 05.
        item(key = "broadcast") {
            Button(
                onClick = onZapsatZaznam,
                enabled = mesta.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.poslat_zpravu)
                )
            }
        }
    }
}

// Stavová obálka – zná ViewModel.
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = viewModel()
) {
    val context = LocalContext.current

    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,

        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)
            onMestoKliknuto(id)
        },

        onPridejMesto = viewModel::pridejMesto,

        onSmazatMesto = viewModel::smazMesto,

        onNazevChange = viewModel::zrusChybuDuplikatu,

        onZapsatZaznam = {

            val prvniMesto = stav.mesta.firstOrNull()

            if (prvniMesto != null) {

                val intent = Intent(
                    ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN
                ).apply {
                    setPackage(context.packageName)

                    putExtra(
                        ZaznamUlozenReceiver.EXTRA_MESTO,
                        prvniMesto.nazev
                    )
                }

                context.sendBroadcast(intent)
            }
        },

        polohaObsah = {
            PolohaKarta(onPolohaPovolena = {})
        }
    )
}

// Obsah nezná ViewModel ani NavController.
// Stav obrazovky dostává přes UiState.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onPridejMesto: (String) -> Boolean,
    onSmazatMesto: (Int) -> Unit,
    onNazevChange: () -> Unit,
    onZapsatZaznam: () -> Unit,
    modifier: Modifier = Modifier,
    polohaObsah: @Composable () -> Unit = {}
) {

    // Rozepsaný text je lokální stav vstupního pole,
    // proto patří do rememberSaveable v UI, nikoli do ViewModelu.
    var rozepsanyNazev by rememberSaveable {
        mutableStateOf("")
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.mesta_titulek)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            PridatMestoRadek(
                nazev = rozepsanyNazev,
                jeChyba = stav.jeDuplikat,

                onNazevChange = { novyText ->
                    rozepsanyNazev = novyText
                    onNazevChange()
                },

                onPridat = {
                    if (onPridejMesto(rozepsanyNazev)) {
                        rozepsanyNazev = ""
                    }
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            MestaSeznam(
                mesta = stav.mesta,
                vybraneMestoId = stav.vybraneMestoId,
                onMestoKliknuto = onMestoKliknuto,
                onSmazatMesto = onSmazatMesto,
                onZapsatZaznam = onZapsatZaznam,
                modifier = Modifier.weight(1f),
                polohaObsah = polohaObsah
            )
        }
    }
}

// Ukázková data pouze pro náhledy.
// Skutečný seznam se bere z MestaZdroj.
private val nahledMesta = listOf(
    Mesto(1, "Zlín", 21.4),
    Mesto(2, "Brno", 23.1),
    Mesto(3, "Ostrava", 19.8)
)

@Preview(
    name = "Karta – světlá",
    showBackground = true
)
@Preview(
    name = "Karta – tmavá",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        MestoKarta(
            mesto = nahledMesta.first(),
            onOtevrit = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Vybrané město",
    showBackground = true
)
@Composable
private fun MestoVybranePreview() {
    MeteoDenikTheme {
        MestoKarta(
            mesto = nahledMesta[1],
            vybrane = true,
            onOtevrit = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Neznámá teplota",
    showBackground = true
)
@Composable
private fun MestoBezTeplotyPreview() {
    MeteoDenikTheme {
        MestoKarta(
            mesto = Mesto(
                id = 4,
                nazev = "Uherské Hradiště",
                teplotaC = null
            ),
            onOtevrit = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Obrazovka – světlá",
    showBackground = true
)
@Preview(
    name = "Obrazovka – tmavá",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = nahledMesta,
                vybraneMestoId = 2
            ),
            onMestoKliknuto = {},
            onPridejMesto = { true },
            onSmazatMesto = {},
            onNazevChange = {},
            onZapsatZaznam = {}
        )
    }
}

@Preview(
    name = "Prázdný seznam",
    showBackground = true
)
@Composable
private fun SeznamMestPrazdnyPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(),
            onMestoKliknuto = {},
            onPridejMesto = { true },
            onSmazatMesto = {},
            onNazevChange = {},
            onZapsatZaznam = {}
        )
    }
}

@Preview(
    name = "Chyba – duplicitní město",
    showBackground = true
)
@Composable
private fun SeznamMestChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = nahledMesta,
                jeDuplikat = true
            ),
            onMestoKliknuto = {},
            onPridejMesto = { false },
            onSmazatMesto = {},
            onNazevChange = {},
            onZapsatZaznam = {}
        )
    }
}
