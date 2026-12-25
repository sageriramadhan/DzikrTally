package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.Vibration
import id.my.sageri.dzikrtally.domain.buzzPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuzzPatternTest {
    private fun timings(buzz: Buzz, level: Vibration) = buzzPattern(buzz, level)!!.timings.toList()

    @Test
    fun `mati tidak menghasilkan getaran`() = Buzz.entries.forEach { assertNull(buzzPattern(it, Vibration.OFF)) }

    @Test
    fun `setiap tingkat berbeda tanpa bergantung pada kekuatan motor`() = Buzz.entries.forEach { buzz ->
        val patterns = listOf(Vibration.LIGHT, Vibration.MEDIUM, Vibration.STRONG).map { timings(buzz, it) }
        assertEquals(3, patterns.toSet().size)
    }

    @Test
    fun `setiap pola dimulai dan diakhiri dengan nyala`() = Buzz.entries.forEach { buzz ->
        listOf(Vibration.LIGHT, Vibration.MEDIUM, Vibration.STRONG).forEach {
            val pattern = timings(buzz, it)
            assertEquals(1, pattern.size % 2)
            assertTrue(pattern.all { ms -> ms > 0 })
        }
    }

    @Test
    fun `pertanyaan sesi bergetar tiga kali di semua tingkat`() =
        listOf(Vibration.LIGHT, Vibration.MEDIUM, Vibration.STRONG).forEach {
            assertEquals(2, timings(Buzz.ASK, it).filterIndexed { i, ms -> i % 2 == 1 && ms >= 200 }.size)
        }

    @Test
    fun `getaran pinch dan getaran hitungan diatur terpisah`() {
        val settings = Settings(vibration = Vibration.OFF, pinchVibration = Vibration.STRONG)
        assertEquals(Vibration.STRONG, settings.vibrationOf(Buzz.PINCH))
        (Buzz.entries - Buzz.PINCH).forEach { assertEquals(Vibration.OFF, settings.vibrationOf(it)) }
    }

    @Test
    fun `tanda pinch selalu lebih pendek daripada getar lain`() = listOf(Vibration.LIGHT, Vibration.MEDIUM, Vibration.STRONG).forEach { level ->
        (Buzz.entries - Buzz.PINCH).forEach { assertTrue(timings(Buzz.PINCH, level).sum() < timings(it, level).sum()) }
    }

    @Test
    fun `getar target lebih lama daripada getar kelipatan`() =
        listOf(Vibration.LIGHT, Vibration.MEDIUM, Vibration.STRONG).forEach {
            assertTrue(timings(Buzz.TARGET, it).sum() > 2 * timings(Buzz.MULTIPLE, it).sum())
        }
}
