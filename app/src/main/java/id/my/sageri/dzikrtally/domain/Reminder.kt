package id.my.sageri.dzikrtally.domain

import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Locale

/** Isi pengingat pada jam yang ditentukan. */
sealed interface Reminder {
    /** Belum ada dzikir sama sekali hari ini. */
    data object NotYet : Reminder

    /** Sesi hari ini belum mencapai target. */
    data class Continue(val id: String, val count: Int, val target: Int) : Reminder

    companion object {
        /**
         * Null jika tidak perlu mengingatkan. Sesi dari hari sebelumnya tidak diingatkan, dan dzikir
         * bebas tidak punya [target]. Setelah target tercapai, sisa hitungannya bukan sesi yang belum tuntas.
         */
        fun of(state: CounterState, target: Int?, today: Long): Reminder? = when {
            state.history.total(today) == 0 -> NotYet
            target == null || state.targetReached || state.count !in 1 until target -> null
            state.activeId !in state.history.days[today].orEmpty() -> null
            else -> Continue(state.activeId, state.count, target)
        }
    }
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
