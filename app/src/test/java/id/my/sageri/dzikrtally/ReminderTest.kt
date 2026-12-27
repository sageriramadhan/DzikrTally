package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.FREE_ID
import id.my.sageri.dzikrtally.domain.History
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.Reminder
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TimePart
import id.my.sageri.dzikrtally.domain.nextReminder
import id.my.sageri.dzikrtally.domain.stepTime
import id.my.sageri.dzikrtally.domain.timeText
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderTest {
    private val today = 10L

    private fun state(id: String, count: Int, vararg days: Pair<Long, Map<String, Int>>, reached: Boolean = false) =
        CounterState(id, count, reached, history = History(mapOf(*days)))

    private fun next(now: String, times: List<Int> = Settings.REMINDER_TIMES) =
        nextReminder(ZonedDateTime.parse(now), times)?.toString()

    @Test
    fun `belum dzikir hari ini diingatkan walau kemarin ada sesi yang belum tuntas`() {
        assertEquals(Reminder.NotYet, Reminder.of(CounterState(), null, today))
        assertEquals(Reminder.NotYet, Reminder.of(state("istigfar", 45, 9L to mapOf("istigfar" to 45)), 100, today))
    }

    @Test
    fun `sesi hari ini yang belum tuntas diingatkan untuk dilanjutkan`() {
        assertEquals(
            Reminder.Continue("istigfar", 45, 100),
            Reminder.of(state("istigfar", 45, today to mapOf("istigfar" to 45)), 100, today),
        )
    }

    @Test
    fun `sesi kemarin tidak diingatkan setelah dzikir lain dikerjakan hari ini`() =
        assertNull(Reminder.of(state("istigfar", 45, 9L to mapOf("istigfar" to 45), today to mapOf("tasbih" to 33)), 100, today))

    @Test
    fun `tidak mengingatkan jika tidak ada sisa sesi`() {
        val done = today to mapOf("istigfar" to 100, FREE_ID to 7)
        assertNull(Reminder.of(state("istigfar", 100, done, reached = true), 100, today))
        assertNull(Reminder.of(state("istigfar", 99, done, reached = true), 100, today))
        assertNull(Reminder.of(state("istigfar", 0, done), 100, today))
        assertNull(Reminder.of(state(FREE_ID, 7, done), null, today))
    }

    @Test
    fun `memilih jam terdekat dan berlanjut ke esok hari`() {
        assertEquals("2026-12-27T12:30+07:00", next("2026-12-27T08:00+07:00"))
        assertEquals("2026-12-27T18:30+07:00", next("2026-12-27T12:30+07:00"))
        assertEquals("2026-12-28T12:30+07:00", next("2026-12-27T18:30:01+07:00"))
        assertEquals("2027-01-01T05:00+07:00", next("2026-12-31T21:00+07:00", listOf(20 * 60, 5 * 60)))
        assertNull(next("2026-12-27T08:00+07:00", emptyList()))
    }

    @Test
    fun `jam mengikuti zona waktu pengguna, termasuk saat waktu musim panas berganti`() {
        assertEquals("2026-12-27T12:30+08:00[Asia/Makassar]", next("2026-12-27T09:00+08:00[Asia/Makassar]"))
        assertEquals("2026-03-29T12:30+02:00[Europe/Berlin]", next("2026-03-28T20:00+01:00[Europe/Berlin]"))
    }

    @Test
    fun `jam ditulis 24 jam sesuai bahasa`() {
        assertEquals("12.30", timeText(750, Language.ID))
        assertEquals("05:05", timeText(305, Language.EN))
        assertEquals("00:00", timeText(0, Language.AR))
    }

    @Test
    fun `mengubah jam dan menit tidak saling memengaruhi`() {
        assertEquals(13 * 60 + 30, stepTime(750, TimePart.HOUR, 1))
        assertEquals(23 * 60 + 5, stepTime(5, TimePart.HOUR, -1))
        assertEquals(5, stepTime(23 * 60 + 5, TimePart.HOUR, 1))
        assertEquals(12 * 60, stepTime(12 * 60 + 55, TimePart.MINUTE, 1))
        assertEquals(12 * 60 + 55, stepTime(12 * 60, TimePart.MINUTE, -1))
    }

    @Test
    fun `pengingat mati secara bawaan`() = assertFalse(Settings().reminder)
}
