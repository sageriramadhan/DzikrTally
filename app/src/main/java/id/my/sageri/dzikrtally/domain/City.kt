package id.my.sageri.dzikrtally.domain

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Kota atau kabupaten di Indonesia. [zone] adalah selisih jamnya dari UTC: 7 WIB, 8 WITA, 9 WIT. */
data class City(val province: String, val name: String, val place: Place, val zone: Int)

/** Lebih jauh dari ini dianggap di luar Indonesia. */
const val MAX_CITY_KM = 100.0

/** Isi [text]: provinsi;nama;lintang;bujur;koreksi;zona, dengan satu baris judul. */
fun parseCities(text: String): List<City> = text.lineSequence().drop(1).filter { it.isNotBlank() }.map { line ->
    val (province, name, latitude, longitude, rest) = line.trimEnd().split(";", limit = 5)
    val (highland, zone) = rest.split(";")
    City(province, name, Place(latitude.toDouble(), longitude.toDouble(), Highland.entries[highland.toInt()]), zone.toInt())
}.toList()

/** Kota terdekat, atau null jika semuanya lebih jauh dari [MAX_CITY_KM]. */
fun List<City>.nearest(latitude: Double, longitude: Double): City? =
    map { it to distanceKm(latitude, longitude, it.place.latitude, it.place.longitude) }
        .minByOrNull { it.second }?.takeIf { it.second <= MAX_CITY_KM }?.first

internal fun distanceKm(latitude1: Double, longitude1: Double, latitude2: Double, longitude2: Double): Double {
    val a = Math.toRadians(latitude1)
    val b = Math.toRadians(latitude2)
    val x = sin((b - a) / 2)
    val y = sin(Math.toRadians(longitude2 - longitude1) / 2)
    return 2 * 6371 * asin(sqrt(x * x + cos(a) * cos(b) * y * y).coerceAtMost(1.0))
}
