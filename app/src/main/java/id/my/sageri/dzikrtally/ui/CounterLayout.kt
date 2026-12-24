package id.my.sageri.dzikrtally.ui

/**
 * Pembagian ruang penghitung saat ada bacaan yang disembunyikan, dalam satuan kanvas 432.
 * Makin banyak yang disembunyikan, makin besar angka dan tombolnya.
 */
internal class CounterLayout(hidden: Int) {
    /** Garis tengah tombol -1 dan Reset. */
    val button = when (hidden) {
        0 -> 80
        1 -> 88
        2 -> 96
        else -> 104
    }
    val buttonGap = if (hidden == 0) 24 else 20

    /** Tombol yang lebih besar naik sedikit supaya tidak menyentuh cincin. */
    val buttonTop = when (hidden) {
        0 -> 312
        1 -> 306
        2 -> 297
        else -> 287
    }

    /** Ruang untuk bacaan, angka, dan "dari target". */
    val contentHeight = buttonTop - CONTENT_TOP

    private val largestCount = when (hidden) {
        0 -> 96
        1 -> 122
        2 -> 144
        else -> 168
    }

    /** Ukuran huruf angka yang muat di bawah bacaan setinggi [textHeight]. */
    fun countSize(textHeight: Int, count: Int): Int =
        lineToSize(contentHeight - textHeight - TARGET_LINE - MIN_GAPS).coerceAtMost(minOf(largestCount, widestCount(count)))

    companion object {
        const val CONTENT_TOP = 66
        const val TARGET_LINE = 28
        private const val MIN_GAPS = 6

        /** Angka panjang dikecilkan supaya tidak menyentuh cincin. */
        fun widestCount(count: Int) = when {
            count > 9_999 -> 100
            count > 999 -> 124
            else -> 168
        }

        fun sizeToLine(size: Int) = size * 88 / 96

        private fun lineToSize(line: Int) = line * 96 / 88
    }
}
