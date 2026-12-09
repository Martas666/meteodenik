package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {

    // Čtení výhradně z databáze.
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    // Obnova zapisuje do databáze.
    // Vrací pouze případný důvod selhání.
    suspend fun obnovPocasi(
        vynutit: Boolean = false
    ): DuvodSelhani?

    suspend fun pridejMesto(nalezene: NalezeneMesto)

    suspend fun smazMesto(mesto: Mesto)

    suspend fun najdiMesta(
        dotaz: String
    ): VysledekSite<List<NalezeneMesto>>
}
