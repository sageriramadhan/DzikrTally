package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Accent
import id.my.sageri.dzikrtally.domain.History
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TodaySummary
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodaySummaryTest {
    private val history = History(
        mapOf(3L to mapOf("tasbih" to 500), 4L to mapOf("tasbih" to 7), 9L to mapOf("tasbih" to 99), 10L to mapOf("tasbih" to 33, "tahmid" to 20)),
    )

    private fun summary(vararg week: Int, language: Language = Language.ID) =
        TodaySummary(10, week.toList(), language, Accent.EMERALD)

    @Test
    fun `menjumlahkan semua dzikir per hari selama tujuh hari terakhir`() {
        val summary = TodaySummary.of(history, 10, Settings(language = Language.MS, accent = Accent.GOLD))
        assertEquals(TodaySummary(10, listOf(7, 0, 0, 0, 0, 99, 53), Language.MS, Accent.GOLD), summary)
        assertEquals(53, summary.total)
        assertFalse(summary.isEmpty)
    }

    @Test
    fun `ganti hari mengosongkan total dan menggeser grafik`() {
        val tomorrow = TodaySummary.of(history, 11, Settings())
        assertTrue(tomorrow.isEmpty)
        assertEquals(listOf(0, 0, 0, 0, 99, 53, 0), tomorrow.week)
    }

    @Test
    fun `batang sebanding dengan hari terbanyak dan hari kosong tetap terlihat`() {
        assertEquals(listOf(76, 38, 14, 8, 8, 8, 19), summary(200, 100, 1, 0, 0, 0, 50).barHeights)
        assertEquals(List(7) { 8 }, summary(0, 0, 0, 0, 0, 0, 0).barHeights)
    }

    @Test
    fun `hari dalam sepekan cocok dengan kalender`() {
        for (date in listOf(LocalDate.of(2026, 12, 26), LocalDate.of(2027, 1, 1), LocalDate.of(1969, 12, 30))) {
            val expected = (6L downTo 0L).map { date.minusDays(it).dayOfWeek.value % 7 }
            assertEquals(expected, TodaySummary.of(History(), date.toEpochDay(), Settings()).weekdays)
        }
    }

    @Test
    fun `pemisah ribuan mengikuti bahasa`() {
        fun text(total: Int, language: Language) = summary(0, 0, 0, 0, 0, 0, total, language = language).totalText
        assertEquals("7", text(7, Language.ID))
        assertEquals("999", text(999, Language.ID))
        assertEquals("1.248", text(1_248, Language.ID))
        assertEquals("1,234,567", text(1_234_567, Language.EN))
        assertEquals("12,345", text(12_345, Language.AR))
    }
}
