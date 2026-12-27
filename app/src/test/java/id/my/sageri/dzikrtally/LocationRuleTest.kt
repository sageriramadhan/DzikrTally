package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.CityMatch
import id.my.sageri.dzikrtally.domain.LOCATION_FRESH_MS
import id.my.sageri.dzikrtally.domain.LOCATION_RECENT_MS
import id.my.sageri.dzikrtally.domain.SavedLocation
import id.my.sageri.dzikrtally.domain.isLocationRecent
import id.my.sageri.dzikrtally.domain.match
import id.my.sageri.dzikrtally.domain.nearest
import id.my.sageri.dzikrtally.domain.needsLocation
import id.my.sageri.dzikrtally.domain.parseCities
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationRuleTest {
    private val source = File("../data/kota.csv").readText().replace("\r\n", "\n")
    private val cities = parseCities(source)
    private val saved = SavedLocation.of(-6.91474, 107.60981, at = 1_000L, offsetMinutes = 420)

    private fun match(latitude: Double, longitude: Double, hours: Int) =
        cities.match(SavedLocation.of(latitude, longitude, 0, hours * 60))

    @Test
    fun `aset aplikasi sama dengan data kota`() =
        assertEquals(source, File("src/main/assets/kota.csv").readText().replace("\r\n", "\n"))

    @Test
    fun `memuat 514 kota dan kabupaten di 38 provinsi tanpa nama ganda`() {
        assertEquals(514, cities.map { it.name }.toSet().size)
        assertEquals(514, cities.size)
        assertEquals(38, cities.map { it.province }.toSet().size)
        assertTrue(cities.all { it.place.latitude in -11.5..6.5 && it.place.longitude in 95.0..141.1 && it.zone in 7..9 })
    }

    @Test
    fun `lokasi dibulatkan supaya letak persisnya tidak tersimpan`() {
        assertEquals(-6.91, saved.latitude, 0.0)
        assertEquals(107.61, saved.longitude, 0.0)
    }

    @Test
    fun `lokasi dicari jika belum ada, sudah 12 jam, atau zona waktunya berubah`() {
        assertTrue(needsLocation(null, 1_000L, 420))
        assertFalse(needsLocation(saved, 1_000L, 420))
        assertFalse(needsLocation(saved, 999L + LOCATION_FRESH_MS, 420))
        assertTrue(needsLocation(saved, 1_000L + LOCATION_FRESH_MS, 420))
        assertTrue(needsLocation(saved, 2_000L, 480))
        assertTrue("jam dimundurkan", needsLocation(saved, 500L, 420))
    }

    @Test
    fun `lokasi di bawah 20 menit langsung dipakai tanpa mencari`() {
        assertTrue(isLocationRecent(1_000L, 1_000L))
        assertTrue(isLocationRecent(1_000L, 999L + LOCATION_RECENT_MS))
        assertFalse(isLocationRecent(1_000L, 1_000L + LOCATION_RECENT_MS))
        assertFalse("jam dimundurkan", isLocationRecent(1_000L, 500L))
    }

    @Test
    fun `menemukan kota terdekat`() {
        assertEquals("Kota Bandung", cities.nearest(-6.91, 107.61)?.name)
        assertEquals("Kota Surabaya", cities.nearest(-7.26, 112.74)?.name)
        assertEquals("Kota Jayapura", cities.nearest(-2.54, 140.70)?.name)
        assertNull("Kuala Lumpur", cities.nearest(3.14, 101.69)?.name)
    }

    @Test
    fun `luar Indonesia dan zona waktu yang berbeda dikenali`() {
        assertEquals("Kota Makassar", (match(-5.14, 119.42, 8) as CityMatch.Found).city.name)
        assertEquals(CityMatch.OutsideIndonesia, match(21.42, 39.83, 3))
        assertTrue("Singapura", match(1.35, 103.82, 8) is CityMatch.ZoneDiffers)
        assertTrue("Makassar dengan jam WIB", match(-5.14, 119.42, 7) is CityMatch.ZoneDiffers)
    }
}
