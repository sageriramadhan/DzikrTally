package id.my.sageri.dzikrtally.domain

import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/** Tempat yang jadwalnya ditampilkan. [place] letak pengguna, atau letak kotanya jika dipilih sendiri. */
data class SchedulePlace(val city: City, val place: Place, val picked: Boolean)

sealed interface PlaceState {
    /** Belum ada lokasi atau kota. Jadwal tidak pernah ditebak. */
    data object Missing : PlaceState
    data class Ready(val at: SchedulePlace) : PlaceState
    data class ZoneDiffers(val city: City) : PlaceState
    data object OutsideIndonesia : PlaceState
}

fun List<City>.placeOf(settings: Settings): PlaceState {
    find { it.name == settings.city }?.let { return PlaceState.Ready(SchedulePlace(it, it.place, picked = true)) }
    val location = settings.location ?: return PlaceState.Missing
    return when (val found = match(location)) {
        is CityMatch.Found -> PlaceState.Ready(
            SchedulePlace(found.city, Place(location.latitude, location.longitude, found.city.place.highland), picked = false),
        )
        is CityMatch.ZoneDiffers -> PlaceState.ZoneDiffers(found.city)
        CityMatch.OutsideIndonesia -> PlaceState.OutsideIndonesia
    }
}

/** Waktu dalam menit sejak 00.00 di zona kotanya. [nextIsTomorrow] setelah Isya, saat berikutnya Subuh besok. */
data class DaySchedule(
    val times: Map<PrayerTime, Int>,
    val next: PrayerTime,
    val nextAt: Int,
    val nextIsTomorrow: Boolean,
    val minutesLeft: Int,
)

/** Memakai zona kotanya, jadi tetap benar walaupun zona waktu jam pengguna berbeda. */
fun scheduleOf(at: SchedulePlace, now: ZonedDateTime): DaySchedule {
    val local = now.withZoneSameInstant(ZoneOffset.ofHours(at.city.zone)).truncatedTo(ChronoUnit.MINUTES)
    val (next, time) = nextPrayer(local, at.place)
    return DaySchedule(
        times = prayerTimes(local.toLocalDate(), at.place, at.city.zone.toDouble()),
        next = next,
        nextAt = time.hour * 60 + time.minute,
        nextIsTomorrow = time.toLocalDate() != local.toLocalDate(),
        minutesLeft = ChronoUnit.MINUTES.between(local, time).toInt(),
    )
}

/** Singkatan resmi zona waktu Indonesia, sama di semua bahasa. */
val City.zoneName get() = when (zone) {
    7 -> "WIB"
    8 -> "WITA"
    else -> "WIT"
}
