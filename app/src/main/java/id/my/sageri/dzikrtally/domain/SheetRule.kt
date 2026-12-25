package id.my.sageri.dzikrtally.domain

/** Menentukan apakah panel daftar terbuka atau tertutup setelah jari dilepas. */
object SheetRule {
    /** Sejauh ini dari posisi awal, panel berpindah walau dilepas tanpa sentakan. */
    const val DISTANCE = 0.25f

    /** Kecepatan sentakan dalam tinggi layar per detik. */
    const val FLING = 1f

    /**
     * [fraction] 0 berarti tertutup dan 1 terbuka penuh. [velocity] positif ke arah membuka.
     * Sentakan menang atas jarak, jadi geseran bisa dibatalkan dengan membalik arah.
     */
    fun opens(wasOpen: Boolean, fraction: Float, velocity: Float) = when {
        velocity >= FLING -> true
        velocity <= -FLING -> false
        wasOpen -> fraction > 1f - DISTANCE
        else -> fraction >= DISTANCE
    }
}
