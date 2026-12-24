package id.my.sageri.dzikrtally.domain

import kotlin.math.abs

/**
 * Mengubah putaran bezel menjadi langkah angka. Satu kejadian paling banyak satu langkah, supaya
 * putaran cepat tidak melompat jauh.
 */
class BezelSteps(private val pixelsPerStep: Float) {
    private var turned = 0f

    /** Hasilnya -1, 0, atau 1. */
    fun turn(pixels: Float): Int {
        // Sisa putaran ke arah sebelumnya tidak ikut dihitung saat berbalik.
        if (turned * pixels < 0f) turned = 0f
        turned += pixels
        if (abs(turned) < pixelsPerStep) return 0
        val step = if (turned > 0f) 1 else -1
        turned = 0f
        return step
    }
}
