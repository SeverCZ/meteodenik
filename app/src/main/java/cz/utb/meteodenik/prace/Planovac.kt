package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Rozhraní kvůli testům ViewModelu (FakePlanovac bez WorkManageru). */
interface Planovac {
    fun aktualizujJednou()
    fun naplanujPravidelne()
    fun zrusPravidelne()
}

/** Jediné místo, které ví, jak a kdy se aktualizace na pozadí plánují. */
@Singleton
class WorkManagerPlanovac @Inject constructor(
    @param:ApplicationContext private val context: Context
) : Planovac {
    private val workManager get() = WorkManager.getInstance(context)

    // Bez sítě nemá smysl startovat – WorkManager počká, až bude připojení.
    private val omezeni = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Jednorázová aktualizace „hned, jakmile je síť“. Opakované klepnutí nahradí čekající práci. */
    override fun aktualizujJednou() {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setConstraints(omezeni)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(AktualizaceWorker.TAG)
            .build()
        workManager.enqueueUniqueWork(PRACE_JEDNOU, ExistingWorkPolicy.REPLACE, pozadavek)
    }

    /** Pravidelná aktualizace každé 3 hodiny (minimum WorkManageru je 15 min). */
    override fun naplanujPravidelne() {
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(3, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(AktualizaceWorker.TAG)
            .build()
        // KEEP: když už je naplánováno, nic neměníme (nepřesouváme další spuštění).
        workManager.enqueueUniquePeriodicWork(PRACE_PRAVIDELNE, ExistingPeriodicWorkPolicy.KEEP, pozadavek)
    }

    override fun zrusPravidelne() {
        workManager.cancelUniqueWork(PRACE_PRAVIDELNE)
    }

    companion object {
        const val PRACE_JEDNOU = "aktualizace_jednou"
        const val PRACE_PRAVIDELNE = "aktualizace_pravidelne"
    }
}
