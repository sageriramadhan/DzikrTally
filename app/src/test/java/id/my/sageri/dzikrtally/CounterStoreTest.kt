package id.my.sageri.dzikrtally

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import id.my.sageri.dzikrtally.data.CounterStore
import id.my.sageri.dzikrtally.domain.CounterState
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
        val state = CounterState("tasbih", 40, true, mapOf("tasbih" to 40, "istigfar" to 70))
        withStore { it.save(state) }
        assertEquals(state, withStore { it.load() })
    }
}
