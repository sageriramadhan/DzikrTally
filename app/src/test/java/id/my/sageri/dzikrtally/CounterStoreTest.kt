package id.my.sageri.dzikrtally

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.my.sageri.dzikrtally.data.CounterStore
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.History
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CounterStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** Membuka berkas dari awal, seperti setelah aplikasi ditutup paksa. */
    private fun <T> withStore(block: suspend (CounterStore) -> T): T = runBlocking {
        val job = Job()
        val file = File(folder.root, "counter.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        block(CounterStore(store)).also { job.cancelAndJoin() }
    }

    @Test
    fun `berkas kosong memberi dzikir bebas dari nol`() {
        assertEquals(CounterState(), withStore { it.load() })
    }

    @Test
    fun `keadaan bertahan setelah dibuka ulang`() {
        val state = CounterState("tasbih", 40, true, mapOf("tasbih" to 40, "istigfar" to 70), lastCountAt = 1_766_800_000_000)
        withStore { it.save(state) }
        assertEquals(state, withStore { it.load() })
    }

    @Test
    fun `riwayat bertahan dan hari yang terhapus ikut hilang dari berkas`() {
        val today = mapOf("tasbih" to 33, "bebas" to 7)
        withStore { it.save(CounterState(history = History(mapOf(19_990L to mapOf("istigfar" to 100), 20_000L to today)))) }
        assertEquals(2, withStore { it.load() }.history.days.size)
        val kept = CounterState(history = History(mapOf(20_000L to today)))
        withStore { it.save(kept) }
        assertEquals(kept, withStore { it.load() })
    }
}
