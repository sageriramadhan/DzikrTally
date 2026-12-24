package id.my.sageri.dzikrtally.domain

import kotlin.math.sqrt

enum class PinchMode { OFF, SINGLE, DOUBLE }

enum class PinchSensitivity { LOW, MEDIUM, HIGH }

/**
 * Mengenali pinch dari akselerometer dan giroskop 100 sampel per detik, tanpa ketergantungan pada Android.
 *
 * Pinch adalah hentakan tajam setelah keadaan yang relatif tenang, disertai sentakan putaran kecil.
 * Benturan jam ke meja hampir tidak memutar jam, dan ayunan tangan tidak tajam, jadi keduanya tidak lolos.
 * Ambangnya dikalibrasi dari rekaman tangan Geri (lihat docs/TAHAPAN.md), bukan angka umum.
 *
 * Keputusan diambil [DELAY] sampel setelah puncak, supaya sentuhan layar yang datang belakangan bisa membatalkannya.
 */
class PinchDetector(mode: PinchMode, sensitivity: PinchSensitivity) {
    private val rule = ruleOf(mode, sensitivity)
    private val times = LongArray(SIZE)
    private val shake = FloatArray(SIZE)
    private val twist = FloatArray(SIZE)
    private var samples = 0L
    private val accel = FloatArray(3)
    private val gyro = FloatArray(3)
    private val gyroBefore = FloatArray(3)
    private var hasGyro = false

    private var firstAt: Long? = null
    private var firstPeak = 0f
    private var lastPinchAt: Long? = null
    private var blockedFrom = 0L
    private var blockedUntil = Long.MIN_VALUE

    fun onGyro(x: Float, y: Float, z: Float) {
        gyro[0] = x
        gyro[1] = y
        gyro[2] = z
        if (!hasGyro) gyro.copyInto(gyroBefore)
        hasGyro = true
    }

    /** true tepat saat satu pinch, atau satu double pinch, dikenali. */
    fun onAccel(timeNs: Long, x: Float, y: Float, z: Float): Boolean {
        if (rule == null || !hasGyro) return false
        if (samples > 0 && timeNs - times[slot(samples - 1)] !in 1..MAX_GAP_NS) reset()
        val now = slot(samples)
        times[now] = timeNs
        shake[now] = if (samples == 0L) 0f else distance(x - accel[0], y - accel[1], z - accel[2])
        twist[now] = distance(gyro[0] - gyroBefore[0], gyro[1] - gyroBefore[1], gyro[2] - gyroBefore[2])
        accel[0] = x
        accel[1] = y
        accel[2] = z
        gyro.copyInto(gyroBefore)
        samples++
        return samples > DELAY + CALM_LONG && decide(rule, samples - 1 - DELAY)
    }

    /** Sentuhan layar atau getaran jam mengguncang sensor, jadi hentakan di sekitarnya diabaikan. */
    fun disturb(timeNs: Long, durationNs: Long = 0) {
        val from = timeNs - BEFORE_TOUCH_NS
        if (from > blockedUntil) blockedFrom = from
        blockedUntil = maxOf(blockedUntil, timeNs + durationNs + AFTER_TOUCH_NS)
    }

    fun reset() {
        samples = 0
        firstAt = null
        lastPinchAt = null
    }

    private fun decide(rule: Rule, index: Long): Boolean {
        val at = times[slot(index)]
        val peak = shake[slot(index)]
        firstAt?.let { if (at - it > PAIR_MAX_NS) firstAt = null }
        if (peak < minOf(rule.peak, rule.secondPeak) || !isPeak(index) || at in blockedFrom..blockedUntil) return false
        lastPinchAt?.let { if (at - it < rule.restNs) return false }

        val turn = (index - 3..index + 4).maxOf { twist[slot(it)] }
        if (turn < rule.minTwist) return false
        val first = firstAt
        if (first != null) {
            if (at - first >= PAIR_MIN_NS && peak >= rule.secondPeak && peak <= MAX_SHARPNESS * turn) return confirm(at)
            // Hentakan awal yang kecil bisa hanya gerakan jari sebelum pinch yang sebenarnya.
            if (peak <= firstPeak) return false
        }
        if (peak < rule.peak || turn > rule.maxTwist || peak > MAX_SHARPNESS * turn || !isAfterCalm(rule, index, peak)) return false
        if (!rule.double) return confirm(at)
        firstAt = at
        firstPeak = peak
        return false
    }

    private fun confirm(at: Long): Boolean {
        firstAt = null
        lastPinchAt = at
        return true
    }

    private fun isPeak(index: Long): Boolean {
        val peak = shake[slot(index)]
        return (1..4).all { shake[slot(index - it)] < peak && shake[slot(index + it)] <= peak }
    }

    private fun isAfterCalm(rule: Rule, index: Long, peak: Float): Boolean {
        val mean = (index - 30..index - 6).sumOf { shake[slot(it)].toDouble() } / 25
        // Nilai terbesar ketiga, supaya satu atau dua lonjakan kecil tidak menggagalkan pinch.
        var a = 0f
        var b = 0f
        var c = 0f
        for (i in index - CALM_LONG..index - 6) {
            val v = shake[slot(i)]
            when {
                v > a -> { c = b; b = a; a = v }
                v > b -> { c = b; b = v }
                v > c -> c = v
            }
        }
        return peak >= rule.overMean * mean && peak >= rule.overBusiest * c
    }

    private fun slot(index: Long) = (index % SIZE).toInt()

    /** [peak] dan [secondPeak] dalam m/s2 per sampel, putaran dalam rad/s per sampel. */
    private class Rule(
        val double: Boolean,
        val peak: Float,
        val secondPeak: Float,
        val overMean: Float,
        val overBusiest: Float,
        val minTwist: Float,
        val maxTwist: Float,
        val restNs: Long,
    )

    companion object {
        private const val SIZE = 64
        private const val DELAY = 10
        private const val CALM_LONG = 50
        private const val MAX_SHARPNESS = 40f
        private const val MAX_GAP_NS = 50_000_000L
        private const val PAIR_MIN_NS = 120_000_000L
        private const val PAIR_MAX_NS = 340_000_000L
        private const val BEFORE_TOUCH_NS = 100_000_000L
        private const val AFTER_TOUCH_NS = 300_000_000L

        private fun distance(x: Float, y: Float, z: Float) = sqrt(x * x + y * y + z * z)

        private fun ruleOf(mode: PinchMode, sensitivity: PinchSensitivity): Rule? {
            fun pick(low: Float, medium: Float, high: Float) = when (sensitivity) {
                PinchSensitivity.LOW -> low
                PinchSensitivity.MEDIUM -> medium
                PinchSensitivity.HIGH -> high
            }
            return when (mode) {
                PinchMode.OFF -> null
                PinchMode.SINGLE -> Rule(false, pick(2.5f, 1.8f, 1.3f), 0f, 4f, 6f, 0.08f, 1.1f, 600_000_000L)
                PinchMode.DOUBLE -> Rule(true, pick(2.3f, 1.6f, 1.4f), pick(3f, 2.3f, 1.8f), 8f, 2f, 0.1f, Float.MAX_VALUE, 600_000_000L)
            }
        }
    }
}
