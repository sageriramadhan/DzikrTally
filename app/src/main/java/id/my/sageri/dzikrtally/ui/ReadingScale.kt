package id.my.sageri.dzikrtally.ui

import androidx.compose.runtime.staticCompositionLocalOf
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TextScale

/**
 * Pengali ukuran bacaan terhadap ukuran Sedang, dari halaman pratinjau di rancangan.
 * Nilai 0 berarti teksnya tidak tampil di penghitung.
 */
internal data class ReadingScale(
    val arabic: Float = 1f,
    val latin: Float = 1f,
    val meaning: Float = 1f,
    /** Banyaknya teks yang disembunyikan pengguna. */
    val hidden: Int = 0,
) {
    /** Untuk layar Detail, yang selalu menampilkan bacaan lengkap. */
    fun allShown() = ReadingScale(shown(arabic), shown(latin), shown(meaning))

    private fun shown(scale: Float) = if (scale == 0f) 1f else scale

    /** Bagian pembesaran dikurangi sampai [amount], yang diperkecil dibiarkan. */
    fun limitGrowth(amount: Float) = copy(arabic = limit(arabic, amount), latin = limit(latin, amount), meaning = limit(meaning, amount))

    fun shrink(by: Float) = copy(arabic = arabic * by, latin = latin * by, meaning = meaning * by)

    private fun limit(scale: Float, amount: Float) = if (scale > 1f) 1f + (scale - 1f) * amount else scale
}

internal fun Settings.readingScale() = ReadingScale(
    arabic = pick(arabicSize, 34f / 40, 48f / 40),
    latin = if (language.showsReading) pick(latinSize, 24f / 28, 34f / 28) else 0f,
    meaning = if (language.showsReading) pick(meaningSize, 22f / 25, 30f / 25) else 0f,
    hidden = when {
        language.showsReading -> listOf(arabicSize, latinSize, meaningSize).count { it == TextScale.HIDDEN }
        // Di bahasa Arab hanya ada teks Arab, jadi menyembunyikannya mengosongkan semua bacaan.
        arabicSize == TextScale.HIDDEN -> 3
        else -> 0
    },
)

private fun pick(size: TextScale, small: Float, large: Float) = when (size) {
    TextScale.SMALL -> small
    TextScale.MEDIUM -> 1f
    TextScale.LARGE -> large
    TextScale.HIDDEN -> 0f
}

internal val LocalReadingScale = staticCompositionLocalOf { ReadingScale() }
