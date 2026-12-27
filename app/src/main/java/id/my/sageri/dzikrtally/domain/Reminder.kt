package id.my.sageri.dzikrtally.domain

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Locale

/** Isi pengingat pada jam yang ditentukan. */
sealed interface Reminder {
    /** Belum ada dzikir sama sekali hari ini, atau sejak waktu sholat [after] masuk. */
    data class NotYet(val after: PrayerTime? = null) : Reminder

    /** Sesi hari ini belum mencapai target. */
    data class Continue(val id: String, val count: Int, val target: Int) : Reminder

    companion object {
        /**
         * Null jika tidak perlu mengingatkan. Sesi dari hari sebelumnya tidak diingatkan, dan dzikir
         * bebas tidak punya [target]. Setelah target tercapai, sisa hitungannya bukan sesi yang belum tuntas.
         * Untuk pengingat setelah sholat, yang diperiksa hitungan sejak waktunya masuk, bukan sejak pagi.
         */
        fun of(state: CounterState, target: Int?, today: Long, alarm: DzikirAlarm): Reminder? = when {
            state.history.total(today) == 0 -> NotYet()
            target != null && !state.targetReached && state.count in 1 until target &&
                state.activeId in state.history.days[today].orEmpty() -> Continue(state.activeId, state.count, target)
            alarm.after != null && state.lastCountAt < alarm.since -> NotYet(alarm.after)
            else -> null
        }
    }
}

/**
 * Waktu Unix dalam ms. [after] waktu sholat yang masuk pada [since], atau null untuk jam tetap. Setelah [until], isinya
 * tidak berlaku lagi: waktu sholat berikutnya sudah masuk, atau hari berganti.
 */
data class DzikirAlarm(val at: Long, val until: Long, val after: PrayerTime? = null, val since: Long = 0) {
    fun isDue(now: Long) = now in at until until
}

/** Tanpa [place], yang dipakai jam tetap dari pengaturan. */
fun nextDzikir(settings: Settings, place: SchedulePlace?, now: ZonedDateTime): DzikirAlarm? {
    if (!settings.reminder) return null
    fun endOfDay(at: Instant) = at.atZone(now.zone).toLocalDate().plusDays(1).atStartOfDay(now.zone).toInstant().toEpochMilli()
    if (place == null) {
        val at = nextReminder(now, settings.reminderTimes)?.toInstant() ?: return null
        return DzikirAlarm(at.toEpochMilli(), endOfDay(at))
    }
    val delay = settings.dzikirDelay.toLong()
    val local = now.withZoneSameInstant(ZoneOffset.ofHours(place.city.zone))
    // Waktu yang sudah masuk tetap dihitung selama jedanya belum habis.
    val (prayer, start) = nextPrayer(local.minusMinutes(delay), place.place, settings.dzikirTimes)
    val at = start.plusMinutes(delay).toInstant()
    val next = nextPrayer(start, place.place).second.toInstant().toEpochMilli()
    return DzikirAlarm(at.toEpochMilli(), minOf(next, endOfDay(at)), prayer, start.toInstant().toEpochMilli())
}

/** Mematikan waktu terakhir juga mematikan pengingatnya, dan bawaannya aktif lagi saat dinyalakan kembali. */
fun Settings.withDzikir(time: PrayerTime, on: Boolean): Settings {
    val times = if (on) dzikirTimes + time else dzikirTimes - time
    return if (times.isEmpty()) copy(reminder = false, dzikirTimes = Settings.DZIKIR_TIMES) else copy(dzikirTimes = times)
}

/** Jam pengingat berikutnya setelah [now], di zona waktu [now]. [times] dalam menit sejak 00.00. */
fun nextReminder(now: ZonedDateTime, times: List<Int>): ZonedDateTime? =
    (0L..1L).flatMap { day ->
        times.map { now.toLocalDate().plusDays(day).atTime(LocalTime.of(it / 60, it % 60)).atZone(now.zone) }
    }.filter { it > now }.minOrNull()

/** Selalu 24 jam dengan angka 0-9. Pemisahnya titik di Indonesia, titik dua di bahasa lain. */
fun timeText(minutes: Int, language: Language): String =
    "%02d%s%02d".format(Locale.ROOT, minutes / 60, if (language == Language.ID) "." else ":", minutes % 60)

enum class TimePart { HOUR, MINUTE }

private const val MINUTE_STEP = 5

/** Mengubah satu bagian saja: menit yang melewati 55 kembali ke 00 tanpa mengubah jamnya. */
fun stepTime(minutes: Int, part: TimePart, by: Int): Int {
    val hour = minutes / 60
    val minute = minutes % 60
    return when (part) {
        TimePart.HOUR -> (hour + by).mod(24) * 60 + minute
        TimePart.MINUTE -> hour * 60 + (minute + by * MINUTE_STEP).mod(60)
    }
}
