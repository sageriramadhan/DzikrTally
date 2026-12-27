package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Highland
import id.my.sageri.dzikrtally.domain.Place
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.nextPrayer
import id.my.sageri.dzikrtally.domain.parseCities
import id.my.sageri.dzikrtally.domain.prayerTimes
import java.io.File
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimesTest {
    private val jakarta = Place(-6.2088, 106.8456)

    private fun next(now: String, place: Place = jakarta) =
        nextPrayer(ZonedDateTime.parse(now), place).let { (time, at) -> "$time ${at.toLocalDateTime()}" }

    @Test
    fun `jadwal Jakarta 27 Desember 2026`() = assertEquals(
        listOf("4:16", "5:36", "11:57", "15:23", "18:11", "19:27"),
        prayerTimes(LocalDate.of(2026, 12, 27), jakarta, 7.0).values.map { "${it / 60}:%02d".format(it % 60) },
    )

    /** Pembandingnya dari myQuran, pihak ketiga. Diambil 27 Desember 2026. */
    @Test
    fun `semua kota berselisih paling jauh 2 menit dari pembanding`() {
        val cities = parseCities(File("../data/kota.csv").readText()).associateBy { it.name }
        val rows = File("src/test/resources/jadwal-pembanding.csv").readLines().drop(1).map { it.split(";") }
        val far = mutableListOf<String>()
        var close = 0
        var total = 0
        rows.forEach { row ->
            val city = cities.getValue(row[0])
            val times = prayerTimes(LocalDate.parse(row[1]), city.place, city.zone.toDouble())
            PrayerTime.entries.forEach { time ->
                val expected = row[2 + time.ordinal].split(":").let { it[0].toInt() * 60 + it[1].toInt() }
                val gap = times.getValue(time) - expected
                total++
                if (abs(gap) <= 1) close++
                if (abs(gap) > 2 && row[0] !in WRONG_IN_SOURCE) far += "${row[0]} ${row[1]} $time $gap"
            }
        }
        assertEquals(cities.keys, rows.map { it[0] }.toSet())
        assertTrue(far.joinToString("\n"), far.isEmpty())
        assertTrue("$close dari $total", close >= total * 0.97)
    }

    @Test
    fun `urutan waktu tidak pernah terbalik sepanjang tahun`() =
        listOf(Place(5.9, 95.3), Place(-11.0, 123.0), Place(-4.1, 138.9, Highland.ALL)).forEach { place ->
            (0L..730L).forEach { day ->
                val times = prayerTimes(LocalDate.of(2026, 1, 1).plusDays(day), place, Math.round(place.longitude / 15).toDouble()).values.toList()
                assertEquals(times.sorted(), times)
            }
        }

    @Test
    fun `waktu bergeser sedikit demi sedikit setiap hari`() {
        var before = prayerTimes(LocalDate.of(2026, 1, 1), jakarta, 7.0)
        (1L..730L).forEach { day ->
            val now = prayerTimes(LocalDate.of(2026, 1, 1).plusDays(day), jakarta, 7.0)
            now.forEach { (time, minutes) -> assertTrue("$time hari $day", abs(minutes - before.getValue(time)) <= 1) }
            before = now
        }
    }

    @Test
    fun `dataran tinggi memajukan Terbit dan memundurkan Maghrib`() {
        val date = LocalDate.of(2026, 12, 27)
        val flat = prayerTimes(date, jakarta, 7.0)
        val high = prayerTimes(date, jakarta.copy(highland = Highland.HORIZON), 7.0)
        val all = prayerTimes(date, jakarta.copy(highland = Highland.ALL), 7.0)
        fun shift(times: Map<PrayerTime, Int>) = PrayerTime.entries.map { (times.getValue(it) - flat.getValue(it)).let { gap -> gap.compareTo(0) } }
        assertEquals(listOf(0, -1, 0, 0, 1, 0), shift(high))
        assertEquals(listOf(-1, -1, 0, 0, 1, 1), shift(all))
    }

    @Test
    fun `sholat berikutnya melewati Terbit dan berlanjut ke Subuh besok`() {
        assertEquals("SUBUH 2026-12-27T04:16", next("2026-12-27T00:00+07:00"))
        assertEquals("DZUHUR 2026-12-27T11:57", next("2026-12-27T04:16+07:00"))
        assertEquals("ASHAR 2026-12-27T15:23", next("2026-12-27T13:00+07:00"))
        assertEquals("SUBUH 2026-12-28T04:17", next("2026-12-27T19:27+07:00"))
        assertEquals("SUBUH 2027-01-01T04:19", next("2026-12-31T23:59+07:00"))
    }

    private companion object {
        /** Pembandingnya bergeser 4 menit di semua waktu, seolah bujurnya meleset 1 derajat. */
        val WRONG_IN_SOURCE = setOf("Kab. Nias Utara", "Kab. Empat Lawang", "Kab. Konawe Kepulauan")
    }
}
