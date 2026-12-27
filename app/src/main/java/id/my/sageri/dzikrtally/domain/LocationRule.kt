package id.my.sageri.dzikrtally.domain

import kotlin.math.roundToInt

/** Lokasi paling sering dicari sekali dalam 12 jam, dan lokasi yang lebih tua dari itu tidak dipakai lagi dari sistem. */
const val LOCATION_FRESH_MS = 12 * 60 * 60 * 1_000L

/**
 * Lokasi semuda ini langsung dipakai, juga saat pengguna meminta pembaruan. Dengan izin lokasi perkiraan, Android
 * menahan pencarian baru selama 10 menit, dan lokasi terakhir yang terlihat bisa tertinggal 10 menit lagi.
 */
const val LOCATION_RECENT_MS = 20 * 60 * 1_000L

/**
 * Di Galaxy Watch7, pencarian pertama pernah baru dijawab setelah 28 detik. Tetap dibatasi supaya baterai tidak
 * terkuras di tempat tanpa sinyal.
 */
const val LOCATION_TIMEOUT_MS = 60_000L

/** [at] waktu lokasinya didapat, dan [offsetMinutes] selisih zona waktu jam dari UTC saat itu. */
data class SavedLocation(val latitude: Double, val longitude: Double, val at: Long, val offsetMinutes: Int) {
    companion object {
        /** Dibulatkan ke 0,01 derajat, sekitar 1 km. Cukup untuk jadwal, dan tidak menyimpan letak persisnya. */
        fun of(latitude: Double, longitude: Double, at: Long, offsetMinutes: Int) =
            SavedLocation(rounded(latitude), rounded(longitude), at, offsetMinutes)

        private fun rounded(degrees: Double) = (degrees * 100).roundToInt() / 100.0
    }
}

/** Waktu yang belum terjadi juga dianggap basi, karena jamnya baru saja diubah. */
fun isLocationFresh(at: Long, now: Long): Boolean = now - at in 0 until LOCATION_FRESH_MS

fun isLocationRecent(at: Long, now: Long): Boolean = now - at in 0 until LOCATION_RECENT_MS

/** Apakah layar Jadwal perlu mencari lokasi baru. Zona waktu yang berubah berarti pengguna mungkin pindah kota. */
fun needsLocation(saved: SavedLocation?, now: Long, offsetMinutes: Int): Boolean =
    saved == null || saved.offsetMinutes != offsetMinutes || !isLocationFresh(saved.at, now)

/**
 * Pencarian tanpa diminta, saat layar Jadwal dibuka. Yang gagal juga dihitung, supaya baterai tidak terpakai
 * berulang kali di tempat tanpa sinyal. Tanpa lokasi tersimpan, pengguna yang memulainya.
 */
fun shouldSearch(settings: Settings, now: Long, offsetMinutes: Int): Boolean =
    settings.city == null && settings.location != null && needsLocation(settings.location, now, offsetMinutes) &&
        !isLocationFresh(settings.locationFailedAt, now)

sealed interface CityMatch {
    data class Found(val city: City) : CityMatch

    /** Kotanya di Indonesia, tetapi zona waktu jamnya berbeda. Misalnya di Singapura, atau jamnya salah atur. */
    data class ZoneDiffers(val city: City) : CityMatch

    data object OutsideIndonesia : CityMatch
}

fun List<City>.match(location: SavedLocation): CityMatch {
    val city = nearest(location.latitude, location.longitude) ?: return CityMatch.OutsideIndonesia
    return if (city.zone * 60 == location.offsetMinutes) CityMatch.Found(city) else CityMatch.ZoneDiffers(city)
}
