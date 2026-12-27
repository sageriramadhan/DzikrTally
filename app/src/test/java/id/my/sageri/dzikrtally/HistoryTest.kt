package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.domain.FREE_ID
import id.my.sageri.dzikrtally.domain.History
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryTest {
    private val catalog = DzikirCatalog.parse(File("../data/dzikir.json").readText())
    private val saved = mutableListOf<CounterState>()
    private var today = 20_000L
    private lateinit var session: DzikirSession

    private fun start(state: CounterState = CounterState("tasbih")) {
        session = DzikirSession(catalog, state, today = { today }, now = { 7_000 }, save = { saved += it }, buzz = {})
    }

    private val days get() = session.state.value.history.days
    private fun tap(times: Int) = repeat(times) { session.increment() }
    private fun undo(times: Int) = repeat(times) { session.decrement() }

    @Test
    fun `sesi yang melewati tengah malam terbagi ke dua tanggal`() {
        start()
        tap(20)
        today++
        tap(13)
        assertEquals(33, session.state.value.count)
        assertEquals(mapOf(20_000L to mapOf("tasbih" to 20), 20_001L to mapOf("tasbih" to 13)), days)
    }

    @Test
    fun `dzikir dicatat terpisah dan dijumlahkan`() {
        start(CounterState(FREE_ID))
        tap(5)
        session.select("tahmid")
        tap(3)
        assertEquals(mapOf(FREE_ID to 5, "tahmid" to 3), days[today])
        assertEquals(8, session.state.value.history.total(today))
    }

    @Test
    fun `kurang mengurangi riwayat tetapi reset tidak`() {
        start()
        tap(10)
        undo(1)
        assertEquals(9, days[today]?.get("tasbih"))
        session.reset()
        assertEquals(9, days[today]?.get("tasbih"))
        undo(1)
        assertEquals("di hitungan 0 tidak ada yang dibatalkan", 9, days[today]?.get("tasbih"))
    }

    @Test
    fun `kurang setelah tengah malam memakai hari ini dulu lalu hari sebelumnya`() {
        start()
        tap(5)
        today++
        tap(2)
        undo(3)
        assertEquals(mapOf(20_000L to mapOf("tasbih" to 4)), days)
    }

    @Test
    fun `hitungan lama tanpa riwayat tidak membuat angka negatif`() {
        start(CounterState("istigfar", 81))
        undo(1)
        assertEquals(80, session.state.value.count)
        assertEquals(emptyMap<Long, Any>(), days)
    }

    @Test
    fun `hanya 14 hari terakhir yang disimpan`() {
        start()
        repeat(20) {
            tap(1)
            today++
        }
        today--
        assertEquals((today - 13..today).toSet(), days.keys)
    }

    @Test
    fun `riwayat kedaluwarsa dihapus saat aplikasi dibuka`() {
        val old = History(mapOf(today - 14 to mapOf("tasbih" to 1), today - 13 to mapOf("tasbih" to 2)))
        start(CounterState("tasbih", history = old))
        assertEquals(setOf(today - 13), days.keys)
        assertEquals(days, saved.single().history.days)
    }

    @Test
    fun `riwayat tetap ada jika dzikir aktif tidak dikenal`() {
        val history = History(mapOf(today to mapOf("tasbih" to 2)))
        start(CounterState("tidak_ada", 5, history = history))
        assertEquals(FREE_ID, session.state.value.activeId)
        assertEquals(history, session.state.value.history)
    }

    @Test
    fun `waktu hitungan terakhir dicatat, dan tidak berubah oleh -1 atau Reset`() {
        start(CounterState("tasbih", 5, lastCountAt = 1_000))
        session.decrement()
        session.reset()
        assertEquals(1_000L, session.state.value.lastCountAt)
        session.increment()
        assertEquals(7_000L, session.state.value.lastCountAt)
    }
}
