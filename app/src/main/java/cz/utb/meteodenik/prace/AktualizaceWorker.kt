package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Stáhne aktuální počasí pro všechna města a uloží ho do Room.
 * UI se překreslí samo přes Flow z databáze – worker nic nevrací do obrazovky.
 */
@HiltWorker
class AktualizaceWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parametry: WorkerParameters,
    private val repository: MeteoRepository
) : CoroutineWorker(context, parametry) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "doWork() pokus ${runAttemptCount + 1} na vlákně ${Thread.currentThread().name}")
        return when (val chyba = repository.obnov()) {
            null -> Result.success()
            // Přechodné chyby (síť, server) → WorkManager to zkusí znovu s backoffem.
            DuvodSelhani.BEZ_PRIPOJENI,
            DuvodSelhani.SERVER_NEODPOVIDA,
            DuvodSelhani.PRILIS_MNOHO_DOTAZU,
            DuvodSelhani.CHYBA_SERVERU,
            DuvodSelhani.JINA_CHYBA_SITE ->
                if (runAttemptCount < MAX_POKUSU) Result.retry() else Result.failure()
            else -> {
                Log.w(TAG, "Trvalá chyba: $chyba")
                Result.failure()
            }
        }
    }

    companion object {
        const val TAG = "AktualizaceWorker"
        private const val MAX_POKUSU = 3
    }
}
