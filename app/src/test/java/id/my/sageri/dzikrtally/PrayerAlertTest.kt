package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.PRAYERS
import id.my.sageri.dzikrtally.domain.PlaceState
import id.my.sageri.dzikrtally.domain.PrayerAlert
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.SavedLocation
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.alertPlace
import id.my.sageri.dzikrtally.domain.movedZone
import id.my.sageri.dzikrtally.domain.nextAlert
import id.my.sageri.dzikrtally.domain.parseCities
import id.my.sageri.dzikrtally.domain.placeOf
import id.my.sageri.dzikrtally.domain.scheduleOf
import id.my.sageri.dzikrtally.domain.withAlert
import java.io.File
import java.time.Instant
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAlertTest {
    private val cities = parseCities(File("src/main/assets/kota.csv").readText())
    private val jaksel = SavedLocation(-6.25, 106.80, 1_766_800_000_000, 420)

    private fun place(city: String) = (cities.placeOf(Settings(city = city)) as PlaceState.Ready).at

    private fun next(now: String, times: Set<PrayerTime> = PRAYERS, city: String = "Jakarta Selatan") =
        nextAlert(place(city), times, ZonedDateTime.parse(now))

    private fun millis(now: String) = ZonedDateTime.parse(now).toInstant().toEpochMilli()

    @Test
    fun `pengingat berikutnya sama dengan jadwal, tanpa Terbit`() {
        val now = "2026-12-27T05:00:00+07:00"
        val schedule = scheduleOf(place("Jakarta Selatan"), ZonedDateTime.parse(now))
        val alert = next(now)!!
        assertEquals(PrayerTime.DZUHUR, alert.time)
        assertEquals(schedule.times[PrayerTime.DZUHUR], alert.minutes)
        assertEquals(alert.minutes, Instant.ofEpochMilli(alert.at).atZone(ZonedDateTime.parse(now).zone).run { hour * 60 + minute })
    }

    @Test
    fun `waktu yang dimatikan dilewati, juga sampai besok`() {
        assertEquals(PrayerTime.ISYA, next("2026-12-27T05:00:00+07:00", setOf(PrayerTime.ISYA))!!.time)
        val subuh = next("2026-12-27T05:00:00+07:00", setOf(PrayerTime.SUBUH))!!
        assertTrue(subuh.at > millis("2026-12-28T03:30:00+07:00"))
        assertNull(next("2026-12-27T05:00:00+07:00", emptySet()))
        assertNull(next("2026-12-27T05:00:00+07:00", setOf(PrayerTime.SUNRISE)))
    }

    @Test
    fun `setelah berbunyi, yang dipasang waktu sesudahnya`() {
        val dzuhur = next("2026-12-27T05:00:00+07:00")!!
        val now = Instant.ofEpochMilli(dzuhur.at).atZone(ZonedDateTime.parse("2026-12-27T05:00:00+07:00").zone)
        assertEquals(PrayerTime.ASHAR, nextAlert(place("Jakarta Selatan"), PRAYERS, now)!!.time)
    }

    @Test
    fun `berlaku sampai waktu berikutnya, dan Subuh sampai Terbit`() {
        val dzuhur = next("2026-12-27T05:00:00+07:00")!!
        assertEquals(next("2026-12-27T13:00:00+07:00")!!.at, dzuhur.until)
        assertEquals("walaupun Ashar dimatikan", dzuhur.until, next("2026-12-27T05:00:00+07:00", setOf(PrayerTime.DZUHUR))!!.until)
        val isya = next("2026-12-27T18:30:00+07:00")!!
        assertEquals(next("2026-12-27T21:00:00+07:00")!!.at, isya.until)
        val subuh = next("2026-12-27T21:00:00+07:00")!!
        val sunrise = scheduleOf(place("Jakarta Selatan"), ZonedDateTime.parse("2026-12-28T00:00:00+07:00")).times.getValue(PrayerTime.SUNRISE)
        assertEquals(sunrise - subuh.minutes, ((subuh.until - subuh.at) / 60_000).toInt())
    }

    @Test
    fun `kota pilihan memakai jam kotanya walaupun zona jam berbeda`() {
        val fromJakarta = next("2026-12-27T14:00:00+07:00", city = "Kota Ambon")!!
        val fromAmbon = next("2026-12-27T16:00:00+09:00", city = "Kota Ambon")!!
        assertEquals(fromAmbon, fromJakarta)
        assertEquals(PrayerTime.MAGHRIB, fromAmbon.time)
        assertNotNull(cities.alertPlace(Settings(location = jaksel, city = "Kota Ambon"), 420))
    }

    @Test
    fun `berhenti tanpa tempat, di luar Indonesia, dan setelah zona waktu berubah`() {
        assertNull(cities.alertPlace(Settings(), 420))
        assertNull(cities.alertPlace(Settings(location = SavedLocation(21.42, 39.83, 0, 180)), 180))
        assertNotNull(cities.alertPlace(Settings(location = jaksel), 420))
        assertNull(cities.alertPlace(Settings(location = jaksel), 480))
        assertFalse(Settings().movedZone(480))
        assertTrue(Settings(location = jaksel).movedZone(480))
        assertFalse("kota dipilih sendiri", Settings(location = jaksel, city = "Kota Ambon").movedZone(480))
    }

    @Test
    fun `alarm yang terlambat lebih dari 10 menit tidak ditampilkan`() {
        val alert = PrayerAlert(PrayerTime.ASHAR, "Jakarta Selatan", 900, 1_000_000, 2_000_000)
        assertTrue(alert.isDue(1_000_000))
        assertTrue(alert.isDue(1_600_000))
        assertFalse(alert.isDue(1_600_001))
        assertFalse("jam dimundurkan", alert.isDue(999_999))
    }

    @Test
    fun `mati secara bawaan, dan mematikan waktu terakhir mematikan pengingatnya`() {
        assertFalse(Settings().prayerAlert)
        assertEquals(5, Settings().prayerAlertTimes.size)
        val one = Settings(prayerAlert = true, prayerAlertTimes = setOf(PrayerTime.ISYA))
        assertEquals(setOf(PrayerTime.ISYA, PrayerTime.SUBUH), one.withAlert(PrayerTime.SUBUH, true).prayerAlertTimes)
        assertEquals(Settings(), one.withAlert(PrayerTime.ISYA, false))
    }
}
