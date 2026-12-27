package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.LOCATION_FRESH_MS
import id.my.sageri.dzikrtally.domain.PlaceState
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.SavedLocation
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.parseCities
import id.my.sageri.dzikrtally.domain.placeOf
import id.my.sageri.dzikrtally.domain.scheduleOf
import id.my.sageri.dzikrtally.domain.shouldSearch
import id.my.sageri.dzikrtally.domain.zoneName
import java.io.File
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {
    private val cities = parseCities(File("src/main/assets/kota.csv").readText())
    private val jaksel = SavedLocation(-6.25, 106.80, 1_766_800_000_000, 420)

    private fun ready(settings: Settings) = (cities.placeOf(settings) as PlaceState.Ready).at

    private fun at(text: String, city: String = "Jakarta Selatan") = scheduleOf(ready(Settings(city = city)), ZonedDateTime.parse(text))

    @Test
    fun `data kota di aplikasi sama dengan sumbernya dan namanya tidak kembar`() {
        assertEquals(File("../data/kota.csv").readText(), File("src/main/assets/kota.csv").readText())
        assertEquals(cities.size, cities.map { it.name }.toSet().size)
    }

    @Test
    fun `tanpa lokasi dan kota tidak ada jadwal`() {
        assertEquals(PlaceState.Missing, cities.placeOf(Settings()))
        assertEquals("nama yang sudah tidak ada", PlaceState.Missing, cities.placeOf(Settings(city = "Kota Lama")))
    }

    @Test
    fun `kota pilihan didahulukan dari lokasi`() {
        val found = ready(Settings(location = jaksel))
        assertEquals("Jakarta Selatan", found.city.name)
        assertEquals(-6.25, found.place.latitude, 0.0)
        assertFalse(found.picked)

        val picked = ready(Settings(location = jaksel, city = "Kota Surabaya"))
        assertEquals("Kota Surabaya", picked.city.name)
        assertEquals(picked.city.place, picked.place)
        assertTrue(picked.picked)
    }

    @Test
    fun `di luar Indonesia dan zona waktu yang berbeda tidak diberi jadwal`() {
        assertEquals(PlaceState.OutsideIndonesia, cities.placeOf(Settings(location = SavedLocation(21.42, 39.83, 0, 180))))
        assertTrue(cities.placeOf(Settings(location = jaksel.copy(offsetMinutes = 480))) is PlaceState.ZoneDiffers)
    }

    @Test
    fun `sisa waktu dihitung per menit dan berganti tepat pada waktunya`() {
        val maghrib = at("2026-12-27T17:00:00+07:00").times.getValue(PrayerTime.MAGHRIB)
        val clock = "%02d:%02d".format(maghrib / 60, maghrib % 60)
        val before = at("2026-12-27T17:00:45+07:00")
        assertEquals(PrayerTime.MAGHRIB, before.next)
        assertEquals(maghrib - 17 * 60, before.minutesLeft)
        assertEquals(PrayerTime.ISYA, at("2026-12-27T$clock:00+07:00").next)
    }

    @Test
    fun `terbit bukan waktu sholat berikutnya`() = assertEquals(PrayerTime.DZUHUR, at("2026-12-27T05:00:00+07:00").next)

    @Test
    fun `setelah Isya berikutnya Subuh besok, dan setelah tengah malam Subuh hari ini`() {
        val night = at("2026-12-27T21:00:00+07:00")
        assertEquals(PrayerTime.SUBUH, night.next)
        assertTrue(night.nextIsTomorrow)
        assertEquals(3 * 60 + night.nextAt, night.minutesLeft)
        assertFalse(at("2026-12-28T00:00:00+07:00").nextIsTomorrow)
    }

    @Test
    fun `jadwal kota pilihan memakai zona kotanya`() {
        val ambon = at("2026-12-27T17:30:00+07:00", "Kota Ambon")
        assertEquals("WIT", ready(Settings(city = "Kota Ambon")).city.zoneName)
        // Pukul 19.30 di Ambon.
        assertTrue(ambon.times.getValue(PrayerTime.MAGHRIB) < 19 * 60 + 30)
        assertTrue(ambon.next == PrayerTime.ISYA || ambon.nextIsTomorrow)
    }

    @Test
    fun `pencarian otomatis hanya untuk lokasi yang sudah lama`() {
        val later = jaksel.at + LOCATION_FRESH_MS
        assertFalse("belum pernah diminta", shouldSearch(Settings(), later, 420))
        assertFalse("masih baru", shouldSearch(Settings(location = jaksel), jaksel.at + 1, 420))
        assertTrue(shouldSearch(Settings(location = jaksel), later, 420))
        assertTrue("zona waktu berubah", shouldSearch(Settings(location = jaksel), jaksel.at + 1, 480))
        assertFalse("memakai kota pilihan", shouldSearch(Settings(location = jaksel, city = "Kota Ambon"), later, 420))
        assertFalse("baru saja gagal", shouldSearch(Settings(location = jaksel, locationFailedAt = later - 1), later, 420))
        assertTrue(shouldSearch(Settings(location = jaksel, locationFailedAt = later), later + LOCATION_FRESH_MS, 420))
    }
}
