package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.parseCities
import id.my.sageri.dzikrtally.domain.PlaceState
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.SchedulePlace
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.cardEntries
import id.my.sageri.dzikrtally.domain.placeOf
import id.my.sageri.dzikrtally.domain.scheduleOf
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardEntryTest {
    private val cities = parseCities(File("src/main/assets/kota.csv").readText())
    private fun place(city: String) = (cities.placeOf(Settings(city = city)) as PlaceState.Ready).at
    private fun ms(text: String) = ZonedDateTime.parse(text).toInstant().toEpochMilli()

    private val midnight = ms("2026-12-28T00:00:00+07:00")
    private val end = ms("2026-12-29T00:00:00+07:00")
    private fun entries(at: SchedulePlace?, now: String = "2026-12-27T10:00:00+07:00") = cardEntries(at, ms(now), midnight, end)

    @Test
    fun `tanpa lokasi kartu hanya berganti di tengah malam`() {
        val parts = entries(null)
        assertEquals(listOf(false, true), parts.map { it.tomorrow })
        assertTrue(parts.all { it.next == null })
        assertEquals(midnight, parts[0].until)
        assertEquals(end, parts[1].until)
    }

    @Test
    fun `potongannya bersambung tanpa celah`() {
        val parts = entries(place("Jakarta Selatan"))
        assertEquals(ms("2026-12-27T10:00:00+07:00"), parts.first().from)
        assertEquals(end, parts.last().until)
        parts.zipWithNext { a, b -> assertEquals(a.until, b.from) }
        assertTrue(parts.all { it.from < it.until })
    }

    @Test
    fun `berganti ke sholat berikutnya tepat saat waktunya masuk`() {
        val order = entries(place("Jakarta Selatan")).map { it.next!!.time }
        val day = listOf(PrayerTime.DZUHUR, PrayerTime.ASHAR, PrayerTime.MAGHRIB, PrayerTime.ISYA)
        // Subuh dua kali: sebelum dan sesudah tengah malam. Terbit bukan sholat, jadi tidak ditampilkan.
        assertEquals(day + PrayerTime.SUBUH + PrayerTime.SUBUH + day + PrayerTime.SUBUH, order)
        for (part in entries(place("Jakarta Selatan"))) assertTrue(part.next!!.at >= part.until)
    }

    @Test
    fun `sama dengan layar jadwal, juga di zona waktu lain`() {
        for (city in listOf("Jakarta Selatan", "Kota Ambon")) for (part in entries(place(city))) {
            val shown = scheduleOf(place(city), Instant.ofEpochMilli(part.from).atZone(ZoneOffset.UTC))
            assertEquals(shown.next, part.next!!.time)
            assertEquals(shown.nextAt, part.next!!.minutes)
        }
    }

    @Test
    fun `sudah lewat batas akhir tidak ada isinya`() {
        assertNull(cardEntries(null, end, midnight, end).firstOrNull())
    }
}
