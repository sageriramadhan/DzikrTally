package id.my.sageri.dzikrtally.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/** Urutannya sama dengan urutan dalam sehari. Terbit bukan waktu sholat, tetapi batas akhir Subuh. */
enum class PrayerTime(val isPrayer: Boolean = true) { SUBUH, SUNRISE(false), DZUHUR, ASHAR, MAGHRIB, ISYA }

/**
 * Jadwal resmi menggeser Terbit dan Maghrib di sebagian dataran tinggi, dan juga Subuh serta Isya di beberapa
 * daerah pegunungan Papua. Geserannya seragam sekitar 4 menit, tidak mengikuti ketinggian sebenarnya.
 */
enum class Highland(internal val horizon: Double, internal val twilight: Double) { NONE(0.0, 0.0), HORIZON(1.0, 0.0), ALL(1.0, 1.0) }

/** Kelima waktu sholat, tanpa Terbit. */
val PRAYERS = PrayerTime.entries.filter { it.isPrayer }.toSet()

data class Place(val latitude: Double, val longitude: Double, val highland: Highland = Highland.NONE)

private const val SUBUH_ANGLE = -20.0
private const val ISYA_ANGLE = -18.0

/** Jari-jari matahari dan pembiasan, dibulatkan ke 1 derajat. */
private const val HORIZON = -1.0

/** Menit pengaman (ikhtiyat). Waktu sholat dibulatkan ke atas, dan Terbit ke bawah. */
private const val SAFETY = 2.0
private const val DZUHUR_SAFETY = 3.0

/**
 * Semua waktu pada [date] dalam menit sejak 00.00, di zona dengan selisih [offsetHours] dari UTC.
 * Kriterianya untuk Indonesia: Subuh -20 derajat, Isya -18 derajat, dan Ashar satu kali bayangan.
 * Tidak berlaku di lintang tinggi, tempat matahari bisa tidak mencapai sudut itu.
 */
fun prayerTimes(date: LocalDate, place: Place, offsetHours: Double): Map<PrayerTime, Int> {
    val horizon = HORIZON - place.highland.horizon
    val asharHeight = { declination: Double -> degrees(atan(1 / (1 + tan(radians(abs(place.latitude - declination)))))) }
    return PrayerTime.entries.associateWith { time ->
        val raw = when (time) {
            PrayerTime.SUBUH -> solve(date, place, offsetHours, 5.0, -1) { SUBUH_ANGLE - place.highland.twilight }
            PrayerTime.SUNRISE -> solve(date, place, offsetHours, 6.0, -1) { horizon }
            PrayerTime.DZUHUR -> solve(date, place, offsetHours, 12.0, 0) { 0.0 }
            PrayerTime.ASHAR -> solve(date, place, offsetHours, 15.0, 1, asharHeight)
            PrayerTime.MAGHRIB -> solve(date, place, offsetHours, 18.0, 1) { horizon }
            PrayerTime.ISYA -> solve(date, place, offsetHours, 19.0, 1) { ISYA_ANGLE - place.highland.twilight }
        }
        val minutes = when (time) {
            PrayerTime.SUNRISE -> floor(raw - SAFETY)
            PrayerTime.DZUHUR -> ceil(raw + DZUHUR_SAFETY)
            else -> ceil(raw + SAFETY)
        }
        minutes.toInt().mod(MINUTES_PER_DAY)
    }
}

private const val MINUTES_PER_DAY = 24 * 60

/** Waktu pertama di antara [times] setelah [now], di zona waktu [now]. Setelah Isya, hasilnya Subuh besok. */
fun nextPrayer(now: ZonedDateTime, place: Place, times: Set<PrayerTime> = PRAYERS): Pair<PrayerTime, ZonedDateTime> =
    (0L..1L).asSequence().flatMap { day ->
        val date = now.toLocalDate().plusDays(day)
        prayerTimes(date, place, date.atTime(LocalTime.NOON).atZone(now.zone).offset.totalSeconds / 3600.0).asSequence()
            .filter { it.key.isPrayer && it.key in times }
            .map { (time, minutes) -> time to date.atTime(LocalTime.of(minutes / 60, minutes % 60)).atZone(now.zone) }
    }.first { it.second > now }

/**
 * Menit sejak 00.00 saat matahari setinggi [height] derajat. [side] -1 sebelum tengah hari, 1 sesudahnya, 0 tepat di
 * puncaknya. Posisi matahari dihitung ulang pada waktu yang ditemukan, karena bergeser sepanjang hari.
 */
private fun solve(
    date: LocalDate, place: Place, offsetHours: Double, guess: Double, side: Int, height: (Double) -> Double,
): Double {
    val midnight = date.toEpochDay() + UNIX_EPOCH_J2000 - offsetHours / 24
    var hour = guess
    repeat(4) {
        val (declination, equation) = sun(midnight + hour / 24)
        val noon = 12 + offsetHours - place.longitude / 15 - equation
        hour = if (side == 0) noon else {
            val latitude = radians(place.latitude)
            val tilt = radians(declination)
            val cosine = (sin(radians(height(declination))) - sin(latitude) * sin(tilt)) / (cos(latitude) * cos(tilt))
            noon + side * degrees(acos(cosine.coerceIn(-1.0, 1.0))) / 15
        }
    }
    return hour * 60
}

/** Hari sejak 1 Januari 2000 pukul 12.00 UTC pada awal 1 Januari 1970. */
private const val UNIX_EPOCH_J2000 = -10_957.5

/** Deklinasi matahari dalam derajat, dan perata waktu dalam jam. [day] dihitung sejak 1 Januari 2000 pukul 12.00 UTC. */
private fun sun(day: Double): Pair<Double, Double> {
    val anomaly = radians(357.529 + 0.98560028 * day)
    val mean = (280.459 + 0.98564736 * day).mod(360.0)
    val longitude = radians(mean + 1.915 * sin(anomaly) + 0.020 * sin(2 * anomaly))
    val tilt = radians(23.439 - 0.00000036 * day)
    val ascension = degrees(atan2(cos(tilt) * sin(longitude), cos(longitude)))
    // Selisihnya selalu kecil, jadi lompatan 360 derajat di sekitar ekuinoks Maret dibuang.
    val equation = ((mean - ascension + 180).mod(360.0) - 180) / 15
    return degrees(asin(sin(tilt) * sin(longitude))) to equation
}

private fun radians(degrees: Double) = Math.toRadians(degrees)

private fun degrees(radians: Double) = Math.toDegrees(radians)
