package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.domain.FREE_ID
import id.my.sageri.dzikrtally.domain.Phase
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.domain.Settings
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionFlowTest {
    private val catalog = DzikirCatalog.parse(File("../data/dzikir.json").readText())
    private val buzzes = mutableListOf<Buzz>()
    private var time = 1_000_000L
    private var settings = Settings()
    private lateinit var flow: SessionFlow

    private val phase get() = flow.state.value.phase
    private val active get() = flow.state.value.active
    private val counter get() = flow.session.state.value

    private fun open(id: String = "tasbih", count: Int = 0, idle: Int = 60) {
        settings = Settings(idleSeconds = idle)
        val session = DzikirSession(catalog, CounterState(id, count), settings = { settings }, today = { 20_000 }, save = {}, buzz = { buzzes += it })
        flow = SessionFlow(session, now = { time }, buzz = { buzzes += it })
        flow.onStart()
    }

    /** Menjalankan waktu seperti penggerak di aplikasi: menunggu tenggat, lalu tick. */
    private fun pass(ms: Long) {
        val end = time + ms
        while (true) {
            val next = flow.nextDeadline() ?: break
            if (next > end) break
            time = maxOf(time, next)
            flow.tick()
        }
        time = end
    }

    private fun tap(times: Int = 1) = repeat(times) { flow.increment() }

    private fun openAtTarget(id: String = "tasbih", target: Int = 33) {
        open(id)
        tap(target)
        assertEquals(Phase.TargetReached, phase)
        pass(1_000)
    }

    @Test
    fun `batas yang dipersingkat di tengah sesi langsung berlaku`() {
        open()
        tap()
        pass(20_000)
        settings = settings.copy(idleSeconds = 30)
        pass(9_999)
        assertEquals(Phase.Dim, phase)
        pass(1)
        assertTrue(phase is Phase.Asking)
    }

    @Test
    fun `di luar sesi tidak ada batas waktu`() {
        open()
        assertFalse(active)
        assertNull(flow.nextDeadline())
        flow.decrement()
        pass(600_000)
        assertEquals(Phase.Counting, phase)
    }

    @Test
    fun `bacaan singkat redup tepat 1,5 detik setelah hitungan terakhir`() {
        open()
        tap()
        assertTrue(active)
        pass(1_000)
        tap()
        pass(1_499)
        assertEquals(Phase.Counting, phase)
        pass(1)
        assertEquals(Phase.Dim, phase)
    }

    @Test
    fun `dzikir bebas redup setelah 1,5 detik`() {
        open(FREE_ID)
        tap()
        pass(1_499)
        assertEquals(Phase.Counting, phase)
        pass(1)
        assertEquals(Phase.Dim, phase)
    }

    @Test
    fun `waktu redup dari pengaturan berlaku untuk semua bacaan`() {
        for (id in listOf("tasbih", FREE_ID, "istigfar")) {
            open(id)
            settings = settings.copy(dimMs = 6_000)
            tap()
            pass(5_999)
            assertEquals(Phase.Counting, phase)
            pass(1)
            assertEquals(Phase.Dim, phase)
        }
    }

    @Test
    fun `bacaan panjang juga redup setelah 1,5 detik`() {
        open("istigfar")
        tap()
        pass(1_499)
        assertEquals(Phase.Counting, phase)
        pass(1)
        assertEquals(Phase.Dim, phase)
    }

    @Test
    fun `redup 15 detik saat arti bergantian`() {
        open("istigfar")
        tap()
        flow.toggleMeaning()
        pass(14_999)
        assertEquals(Phase.Counting, phase)
        pass(1)
        assertEquals(Phase.Dim, phase)
        assertFalse(flow.state.value.alternating)
    }

    @Test
    fun `ketukan di mode redup menghitung tanpa menerangkan`() {
        open()
        tap()
        pass(5_000)
        tap(2)
        assertEquals(3, counter.count)
        assertEquals(Phase.Dim, phase)
    }

    private fun acceptsPinch() = runBlocking { flow.acceptsPinch.first() }

    @Test
    fun `pinch memulai sesi dan menghitung tanpa menerangkan mode redup`() {
        open()
        flow.pinch()
        assertTrue(active)
        pass(5_000)
        assertEquals(Phase.Dim, phase)
        assertTrue(acceptsPinch())
        flow.pinch()
        assertEquals(Phase.Dim, phase)
        assertEquals(2, counter.count)
    }

    @Test
    fun `pinch menjawab Ya tanpa menambah hitungan`() {
        open()
        tap(3)
        pass(60_000)
        assertTrue(phase is Phase.Asking)
        assertTrue(acceptsPinch())
        flow.pinch()
        assertEquals(Phase.Counting, phase)
        assertEquals(3, counter.count)
    }

    @Test
    fun `pinch diabaikan saat target tercapai dan saat ditawari melanjutkan`() {
        openAtTarget()
        assertFalse(acceptsPinch())
        flow.pinch()
        assertEquals(Phase.TargetReached, phase)
        assertEquals(33, counter.count)

        open(count = 5)
        assertEquals(Phase.Resuming, phase)
        assertFalse(acceptsPinch())
        flow.pinch()
        assertEquals(5, counter.count)
    }

    @Test
    fun `pinch bergetar setiap terhitung, dan getar kelipatan menyusul`() {
        open("istigfar")
        repeat(33) { flow.pinch() }
        assertEquals(List(33) { Buzz.PINCH } + Buzz.MULTIPLE, buzzes)
    }

    @Test
    fun `ketukan tidak bergetar dan pinch yang diabaikan juga tidak`() {
        open()
        tap(3)
        flow.setCounterVisible(false)
        flow.pinch()
        assertEquals(emptyList<Buzz>(), buzzes)
    }

    @Test
    fun `pinch diabaikan di luar penghitung`() {
        open()
        tap()
        flow.setCounterVisible(false)
        assertFalse(acceptsPinch())
        flow.pinch()
        assertEquals(1, counter.count)
        flow.setCounterVisible(true)
        assertTrue(acceptsPinch())
    }

    @Test
    fun `menerangkan layar tidak menambah hitungan`() {
        open()
        tap()
        pass(5_000)
        flow.wake()
        assertEquals(Phase.Counting, phase)
        assertEquals(1, counter.count)
        pass(1_499)
        assertEquals(Phase.Counting, phase)
    }

    @Test
    fun `bertanya tepat satu menit setelah hitungan terakhir`() {
        open()
        tap()
        pass(30_000)
        tap()
        pass(59_999)
        assertEquals(Phase.Dim, phase)
        pass(1)
        assertEquals(Phase.Asking(30), phase)
        assertEquals(listOf(Buzz.ASK), buzzes)
    }

    @Test
    fun `batas 30 detik juga berlaku`() {
        open(idle = 30)
        tap()
        pass(30_000)
        assertEquals(Phase.Asking(30), phase)
    }

    @Test
    fun `tanpa jawaban 30 detik aplikasi ditutup dan hitungan tetap`() {
        open()
        tap(5)
        pass(60_000)
        pass(1_000)
        assertEquals(Phase.Asking(29), phase)
        pass(28_999)
        assertEquals(Phase.Asking(1), phase)
        pass(1)
        assertEquals(Phase.Closed, phase)
        assertEquals(5, counter.count)
        assertNull(flow.nextDeadline())
    }

    @Test
    fun `ya kembali ke hitungan terakhir dan tidak menutup`() {
        open()
        tap(5)
        pass(60_000)
        tap()
        flow.answerYes()
        assertEquals(Phase.Counting, phase)
        assertEquals(5, counter.count)
        pass(59_999)
        assertEquals(Phase.Dim, phase)
    }

    @Test
    fun `tidak menutup aplikasi`() {
        open()
        tap()
        pass(60_000)
        flow.answerNo()
        assertEquals(Phase.Closed, phase)
    }

    @Test
    fun `target tercapai dari mode redup dan ketukan sisa diabaikan`() {
        open(count = 0)
        tap(32)
        pass(5_000)
        assertEquals(Phase.Dim, phase)
        tap()
        assertEquals(Phase.TargetReached, phase)
        tap(3)
        pass(799)
        flow.goNext()
        assertEquals(Phase.TargetReached, phase)
        assertEquals(33, counter.count)
        pass(1)
        flow.goNext()
        assertEquals("tahmid", counter.activeId)
    }

    @Test
    fun `lanjut dan ulangi mulai dari nol dengan sesi tetap berjalan`() {
        openAtTarget()
        flow.repeatDzikir()
        assertEquals("tasbih" to 0, counter.activeId to counter.count)
        assertTrue(active)
        tap(33)
        pass(1_000)
        flow.goNext()
        assertEquals("tahmid" to 0, counter.activeId to counter.count)
        assertTrue(active)
    }

    @Test
    fun `setelah hasbalah kembali ke istigfar`() {
        openAtTarget("hasbalah")
        flow.goNext()
        assertEquals("istigfar", counter.activeId)
    }

    @Test
    fun `teruskan melewati target tanpa ditanya lagi`() {
        openAtTarget()
        flow.keepCounting()
        tap(40)
        assertEquals(73, counter.count)
        assertEquals(Phase.Counting, phase)
    }

    @Test
    fun `target yang tidak dijawab ditanya lalu ya kembali ke penghitung`() {
        open()
        tap(33)
        pass(59_999)
        assertEquals(Phase.TargetReached, phase)
        pass(1)
        assertEquals(Phase.Asking(30), phase)
        flow.answerYes()
        assertEquals(Phase.Counting, phase)
        assertEquals(33, counter.count)
    }

    @Test
    fun `dzikir bebas tidak memunculkan target`() {
        open(FREE_ID)
        tap(200)
        assertEquals(Phase.Counting, phase)
    }

    @Test
    fun `reset dan memilih dzikir lain mengakhiri sesi`() {
        open()
        tap(3)
        flow.reset()
        assertFalse(active)
        tap(3)
        flow.select("tahmid")
        assertFalse(active)
        tap(3)
        flow.select("tahmid")
        assertTrue(active)
        assertEquals(3, counter.count)
    }

    @Test
    fun `daftar tidak meredup dan sentuhan menunda pertanyaan`() {
        open()
        tap()
        flow.setCounterVisible(false)
        pass(50_000)
        assertEquals(Phase.Counting, phase)
        flow.onUserInteraction()
        pass(59_999)
        assertEquals(Phase.Counting, phase)
        pass(1)
        assertEquals(Phase.Asking(30), phase)
    }

    @Test
    fun `dibuka di tengah sesi menawarkan lanjutkan`() {
        open(count = 21)
        assertEquals(Phase.Resuming, phase)
        assertFalse(active)
        tap()
        assertEquals(21, counter.count)
        flow.resume()
        assertEquals(Phase.Counting, phase)
        assertTrue(active)
        assertEquals(21, counter.count)
    }

    @Test
    fun `mulai baru menghapus hitungan dan belum memulai sesi`() {
        open(count = 21)
        flow.startOver()
        assertEquals(Phase.Counting, phase)
        assertEquals(0, counter.count)
        assertFalse(active)
    }

    @Test
    fun `keluar sebentar langsung lanjut dan lebih lama ditawari`() {
        open()
        tap(5)
        pass(50_000)
        flow.onStop()
        time += 60_000
        flow.onStart()
        assertEquals(Phase.Counting, phase)
        pass(1_499)
        assertEquals(Phase.Counting, phase)
        flow.onStop()
        time += 60_001
        flow.onStart()
        assertEquals(Phase.Resuming, phase)
    }

    @Test
    fun `dibuka lagi setelah ditutup oleh pertanyaan`() {
        open()
        tap(5)
        pass(90_000)
        assertEquals(Phase.Closed, phase)
        flow.onStop()
        flow.onStart()
        assertEquals(Phase.Resuming, phase)
    }
}
