package cz.utb.meteodenik.data

import android.util.Log
import cz.utb.meteodenik.BuildConfig
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.format.DateTimeParseException
import kotlin.coroutines.cancellation.CancellationException

internal suspend fun <T> bezpecneVolani(
    blok: suspend () -> T
): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())

    } catch (e: CancellationException) {
        throw e

    } catch (e: UnknownHostException) {
        selhani(DuvodSelhani.BEZ_PRIPOJENI, e)

    } catch (e: SocketTimeoutException) {
        selhani(DuvodSelhani.SERVER_NEODPOVIDA, e)

    } catch (e: HttpException) {
        selhani(
            when {
                e.code() == 429 ->
                    DuvodSelhani.PRILIS_MNOHO_DOTAZU

                e.code() in 400..499 ->
                    DuvodSelhani.CHYBA_POZADAVKU

                else ->
                    DuvodSelhani.CHYBA_SERVERU
            },
            e
        )

    } catch (e: SerializationException) {
        selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)

    } catch (e: DateTimeParseException) {
        selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)

    } catch (e: IOException) {
        selhani(DuvodSelhani.JINA_CHYBA_SITE, e)
    }

private fun selhani(
    duvod: DuvodSelhani,
    vyjimka: Exception
): VysledekSite.Selhani {

    if (BuildConfig.DEBUG) {
        Log.w("Sit", duvod.name, vyjimka)
    }

    return VysledekSite.Selhani(duvod)
}
