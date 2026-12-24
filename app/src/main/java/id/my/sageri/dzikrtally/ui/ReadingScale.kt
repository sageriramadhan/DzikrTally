package id.my.sageri.dzikrtally.ui

import androidx.compose.runtime.staticCompositionLocalOf
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TextScale

/** Pengali ukuran bacaan terhadap ukuran Sedang, dari halaman pratinjau di rancangan. */
internal data class ReadingScale(val arabic: Float = 1f, val latin: Float = 1f, val meaning: Float = 1f) {
    /** Bagian pembesaran dikurangi sampai [amount], yang diperkecil dibiarkan. */
    fun limitGrowth(amount: Float) = ReadingScale(limit(arabic, amount), limit(latin, amount), limit(meaning, amount))

    private fun limit(scale: Float, amount: Float) = if (scale > 1f) 1f + (scale - 1f) * amount else scale
}

internal fun Settings.readingScale() = ReadingScale(
    arabic = pick(arabicSize, 34f / 40, 48f / 40),
    latin = pick(latinSize, 24f / 28, 34f / 28),
    meaning = pick(meaningSize, 22f / 25, 30f / 25),
)

private fun pick(size: TextScale, small: Float, large: Float) = when (size) {
    TextScale.SMALL -> small
    TextScale.MEDIUM -> 1f
    TextScale.LARGE -> large
}

internal val LocalReadingScale = staticCompositionLocalOf { ReadingScale() }
