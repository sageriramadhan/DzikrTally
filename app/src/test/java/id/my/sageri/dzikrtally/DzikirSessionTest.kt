package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.domain.FREE_ID
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DzikirSessionTest {
    private val catalog = DzikirCatalog.parse(File("../data/dzikir.json").readText())
    private val saved = mutableListOf<CounterState>()
    private val buzzes = mutableListOf<Pair<Int, Buzz>>()
    private lateinit var session: DzikirSession

    private fun start(id: String = FREE_ID, count: Int = 0) {
        session = DzikirSession(
            catalog, CounterState(id, count),
            today = { 20_000 },
            save = { saved += it },
            buzz = { buzzes += session.state.value.count to it },
        )
    }

    private val count get() = session.state.value.count
    private fun tap(times: Int) = repeat(times) { session.increment() }

    @Test
    fun `tambah kurang dan reset`() {
        start()
        tap(3)
        assertEquals(3, count)
        session.decrement()
        assertEquals(2, count)
        session.reset()
        assertEquals(0, count)
    }

    @Test
    fun `kurang berhenti di nol`() {
        start(count = 1)
        repeat(3) { session.decrement() }
        assertEquals(0, count)
    }

    @Test
    fun `setiap perubahan disimpan`() {
        start()
        tap(2)
        session.decrement()
        assertEquals(listOf(1, 2, 1), saved.map { it.count })
    }

    @Test
    fun `getar 33 66 99 lalu target di 100`() {
        start("istigfar")
        tap(133)
        assertEquals(
            listOf(33 to Buzz.MULTIPLE, 66 to Buzz.MULTIPLE, 99 to Buzz.MULTIPLE,
                100 to Buzz.TARGET, 132 to Buzz.MULTIPLE),
            buzzes,
        )
    }

    @Test
    fun `target dan kelipatan bersamaan hanya getar target`() {
        start("tasbih")
        tap(33)
        assertEquals(listOf(33 to Buzz.TARGET), buzzes)
    }

    @Test
    fun `target hanya ditandai sekali sampai kembali ke nol`() {
        start("tasbih")
        session.setTarget("tasbih", 5)
        tap(5)
        session.decrement()
        tap(1)
        assertEquals(1, buzzes.size)
        repeat(5) { session.decrement() }
        tap(5)
        assertEquals(listOf(5 to Buzz.TARGET, 5 to Buzz.TARGET), buzzes)
    }

    @Test
    fun `dzikir bebas tanpa target tetapi tetap getar kelipatan`() {
        start()
        assertNull(session.target(FREE_ID))
        tap(100)
        assertEquals(listOf(33, 66, 99), buzzes.map { it.first })
        assertEquals(setOf(Buzz.MULTIPLE), buzzes.map { it.second }.toSet())
    }

    @Test
    fun `memilih dzikir aktif melanjutkan dan yang lain mulai dari nol`() {
        start("tasbih", 21)
        session.select("tasbih")
        assertEquals(21, count)
        session.select("tahmid")
        assertEquals("tahmid", session.state.value.activeId)
        assertEquals(0, count)
    }

    @Test
    fun `target baru langsung dipakai dan dibatasi 1 sampai 999`() {
        start("tasbih", 2)
        session.setTarget("tasbih", 3)
        tap(1)
        assertEquals(listOf(3 to Buzz.TARGET), buzzes)
        session.setTarget("tasbih", 0)
        assertEquals(1, session.target("tasbih"))
        session.setTarget("tasbih", 1000)
        assertEquals(999, session.target("tasbih"))
    }

    @Test
    fun `target dinaikkan setelah tercapai ditandai lagi`() {
        start("tasbih")
        tap(40)
        session.setTarget("tasbih", 45)
        tap(5)
        assertEquals(listOf(33 to Buzz.TARGET, 45 to Buzz.TARGET), buzzes)
    }

    @Test
    fun `mulai dari detail melanjutkan hanya di bawah target`() {
        start("tasbih", 21)
        session.startFromDetail("tasbih")
        assertEquals(21, count)
        session.setTarget("tasbih", 21)
        session.startFromDetail("tasbih")
        assertEquals(0, count)
    }

    @Test
    fun `id tersimpan yang tidak dikenal kembali ke dzikir bebas`() {
        start("sudah_dihapus", 7)
        assertEquals(CounterState(), session.state.value)
    }
}
