package id.my.sageri.dzikrtally.domain

import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** Alarm yang lebih terlambat dari ini tidak ditampilkan lagi. */
private const val ALERT_LATE_MS = 10 * 60 * 1_000L

/** [at] dan [until] waktu Unix dalam ms, dan [minutes] jamnya sejak 00.00 di zona [city]. */
data class PrayerAlert(val time: PrayerTime, val city: String, val minutes: Int, val at: Long, val until: Long) {
    fun isDue(now: Long) = now - at in 0..ALERT_LATE_MS
}

/** Lokasi terakhir didapat di zona waktu lain, jadi pengguna mungkin sudah pindah kota. */
fun Settings.movedZone(offsetMinutes: Int) = city == null && location != null && location.offsetMinutes != offsetMinutes

/** Tempat untuk pengingat, atau null jika lokasinya belum ada atau tidak bisa dipercaya lagi. */
fun List<City>.alertPlace(settings: Settings, offsetMinutes: Int): SchedulePlace? =
    if (settings.movedZone(offsetMinutes)) null else (placeOf(settings) as? PlaceState.Ready)?.at

/** Pengingat berikutnya setelah [now] di antara [times]. Berlaku sampai waktu berikutnya, dan Subuh sampai Terbit. */
fun nextAlert(at: SchedulePlace, times: Set<PrayerTime>, now: ZonedDateTime): PrayerAlert? {
    if (times.none { it.isPrayer }) return null
    val (time, start) = nextPrayer(now.withZoneSameInstant(ZoneOffset.ofHours(at.city.zone)), at.place, times)
    val end = if (time == PrayerTime.SUBUH) {
        val sunrise = prayerTimes(start.toLocalDate(), at.place, at.city.zone.toDouble()).getValue(PrayerTime.SUNRISE)
        start.with(LocalTime.of(sunrise / 60, sunrise % 60))
    } else nextPrayer(start, at.place).second
    return PrayerAlert(
        time, at.city.name, start.hour * 60 + start.minute, start.toInstant().toEpochMilli(), end.toInstant().toEpochMilli(),
    )
}

/** Mematikan waktu terakhir juga mematikan pengingatnya, dan semuanya aktif lagi saat dinyalakan kembali. */
fun Settings.withAlert(time: PrayerTime, on: Boolean): Settings {
    val times = if (on) prayerAlertTimes + time else prayerAlertTimes - time
    return if (times.isEmpty()) copy(prayerAlert = false, prayerAlertTimes = PRAYERS) else copy(prayerAlertTimes = times)
}
