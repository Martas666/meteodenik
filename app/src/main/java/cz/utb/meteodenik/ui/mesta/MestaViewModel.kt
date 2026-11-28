package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = MestaZdroj.mesta.value,
            vybraneMestoId = savedStateHandle.get<Int>(
                KLIC_VYBRANE_MESTO
            )
        )
    )

    val uiState: StateFlow<MestaUiState> =
        _uiState.asStateFlow()

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id

        _uiState.update { stav ->
            stav.copy(vybraneMestoId = id)
        }
    }

    fun pridejMesto(nazev: String): Boolean {

        val upravenyNazev = nazev.trim()

        if (upravenyNazev.isEmpty()) {
            return false
        }

        val existuje = MestaZdroj.mesta.value.any { mesto ->
            mesto.nazev.trim().equals(
                upravenyNazev,
                ignoreCase = true
            )
        }

        if (existuje) {

            _uiState.update { stav ->
                stav.copy(jeDuplikat = true)
            }

            return false
        }

        MestaZdroj.pridej(upravenyNazev)

        _uiState.update { stav ->
            stav.copy(
                mesta = MestaZdroj.mesta.value,
                jeDuplikat = false
            )
        }

        return true
    }

    fun smazMesto(id: Int) {

        MestaZdroj.smaz(id)

        val vybraneId =
            if (_uiState.value.vybraneMestoId == id) {
                null
            } else {
                _uiState.value.vybraneMestoId
            }

        savedStateHandle[KLIC_VYBRANE_MESTO] = vybraneId

        _uiState.update { stav ->
            stav.copy(
                mesta = MestaZdroj.mesta.value,
                vybraneMestoId = vybraneId,
                jeDuplikat = false
            )
        }
    }

    fun zrusChybuDuplikatu() {
        _uiState.update { stav ->
            stav.copy(jeDuplikat = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")
    }
}
