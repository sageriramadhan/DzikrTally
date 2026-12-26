package id.my.sageri.dzikrtally.domain

import kotlin.math.roundToInt

/** Jumlah hari di grafik kartu, termasuk hari ini. */
const val WEEK_DAYS = 7

/**
 * Isi widget dan kartu: gabungan semua dzikir per hari, dengan bahasa dan warna aplikasi.
 * [week] berurutan dari hari terlama, dan yang terakhir adalah [day].
 */
data class TodaySummary(val day: Long, val week: List<Int>, val language: Language, val accent: Accent) {
    val total get() = week.last()

    /** Belum ada dzikir hari ini, jadi yang tampil wajah Sayu dan pesannya. */
    val isEmpty get() = total == 0

    /** Angka 0-9 di semua bahasa. Pemisah ribuan titik di Indonesia, koma di bahasa lain. */
    val totalText: String
        get() = total.toString().reversed().chunked(3).joinToString(if (language == Language.ID) "." else ",").reversed()

    /** Tinggi batang pada kanvas 432. Hari terbanyak setinggi [BAR_MAX], hari kosong tetap terlihat. */
    val barHeights: List<Int>
        get() {
            val most = week.max()
            return week.map { if (it == 0) BAR_EMPTY else (it.toFloat() / most * BAR_MAX).roundToInt().coerceAtLeast(BAR_MIN) }
        }

    /** Urutan hari dalam sepekan untuk tiap batang, 0 untuk Minggu. */
    val weekdays: List<Int>
        get() = week.indices.map { Math.floorMod(day - (WEEK_DAYS - 1) + it + EPOCH_WEEKDAY, WEEK_DAYS) }

    companion object {
        const val BAR_MAX = 76
        const val BAR_MIN = 14
        const val BAR_EMPTY = 8

        /** Hari ke-0 (1 Januari 1970) adalah Kamis. */
        private const val EPOCH_WEEKDAY = 4L

        fun of(history: History, today: Long, settings: Settings) = TodaySummary(
            day = today,
            week = (today - WEEK_DAYS + 1..today).map(history::total),
            language = settings.language,
            accent = settings.accent,
        )
    }
}
