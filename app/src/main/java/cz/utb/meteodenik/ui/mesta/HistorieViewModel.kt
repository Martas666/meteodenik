
package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(HistorieUiState())

    val uiState: StateFlow<HistorieUiState> =
        _uiState.asStateFlow()

    fun nactiHistorii() {

        if (_uiState.value.nacitaSe) return

        viewModelScope.launch {

            _uiState.value = HistorieUiState(
                nacitaSe = true
            )

            try {

                Log.d(
                    "Historie",
                    "ViewModel před: ${Thread.currentThread().name}"
                )

                val hodnoty =
                    zdroj.tydenniHistorie("Zlín")

                Log.d(
                    "Historie",
                    "ViewModel po: ${Thread.currentThread().name}"
                )

                _uiState.update {
                    it.copy(
                        hodnoty = hodnoty,
                        chyba = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        chyba = e.message ?: "Neznámá chyba"
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(nacitaSe = false)
                }
            }
        }
    }
}
