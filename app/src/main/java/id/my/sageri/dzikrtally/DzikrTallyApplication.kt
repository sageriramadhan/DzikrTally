package id.my.sageri.dzikrtally

import android.app.Application
import android.os.SystemClock
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import id.my.sageri.dzikrtally.data.CounterStore
import id.my.sageri.dzikrtally.data.Haptics
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.domain.SessionFlow
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private val Application.counterDataStore by preferencesDataStore(
    name = "counter",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Sesi hidup selama proses aplikasi, jadi penulisan tidak terputus saat layar ditutup. */
class DzikrTallyApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _flow = MutableStateFlow<SessionFlow?>(null)

    /** Null selama data masih dibaca. */
    val flow: StateFlow<SessionFlow?> = _flow

    override fun onCreate() {
        super.onCreate()
        val store = CounterStore(counterDataStore)
        val haptics = Haptics(this)
        // Satu penulis berurutan. Jika ketukan lebih cepat dari penulisan, yang terbaru menang.
        val pending = Channel<CounterState>(Channel.CONFLATED)
        scope.launch {
            val catalog = assets.open("dzikir.json").bufferedReader().use { it.readText() }
                .let(DzikirCatalog::parse)
            val session = DzikirSession(
                catalog = catalog,
                initial = store.load(),
                today = { LocalDate.now().toEpochDay() },
                save = { pending.trySend(it) },
                buzz = haptics::play,
            )
            _flow.value = SessionFlow(session, now = SystemClock::elapsedRealtime, buzz = haptics::play)
            for (state in pending) store.save(state)
        }
    }
}
