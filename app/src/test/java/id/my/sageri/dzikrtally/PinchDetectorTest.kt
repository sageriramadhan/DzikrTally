package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.PinchDetector
import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSensitivity
import kotlin.math.abs
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Test

/** Gerakan buatan. Akurasi dengan rekaman asli diukur di PinchRecordingTest. */
class PinchDetectorTest {
    private val ms = 1_000_000L

    /** Hentakan selama tiga sampel pada [at] (ms), beserta putaran [twist]. */
    private class Hit(val at: Int, val force: Float = 6f, val twist: Float = 0.3f)

    private fun run(
        mode: PinchMode,
        hits: List<Hit>,
        sensitivity: PinchSensitivity = PinchSensitivity.MEDIUM,
        lengthMs: Int = 4_000,
        sway: Float = 0f,
        touches: List<Int> = emptyList(),
        vibrations: List<Pair<Int, Int>> = emptyList(),
    ): Int {
        val detector = PinchDetector(mode, sensitivity)
        var found = 0
        for (t in 0 until lengthMs step 10) {
            touches.filter { it in t until t + 10 }.forEach { detector.disturb(it * ms) }
            vibrations.filter { it.first in t until t + 10 }.forEach { detector.disturb(it.first * ms, it.second * ms) }
            val hit = hits.firstOrNull { abs(it.at - t) <= 5 }
            val noise = if (t % 20 == 0) 0.05f else -0.05f
            detector.onGyro(hit?.twist ?: 0f, sway * sin(t / 300f), 0f)
            if (detector.onAccel(t * ms, noise + (hit?.force ?: 0f), sway * 4 * sin(t / 300f), 9.8f)) found++
        }
        return found
    }

    @Test
    fun `satu pinch dihitung sekali`() = assertEquals(1, run(PinchMode.SINGLE, listOf(Hit(1_500))))

    @Test
    fun `pinch berurutan dihitung semua`() =
        assertEquals(3, run(PinchMode.SINGLE, listOf(Hit(1_000), Hit(1_800), Hit(2_600))))

    @Test
    fun `double pinch dihitung sekali`() =
        assertEquals(1, run(PinchMode.DOUBLE, listOf(Hit(1_500), Hit(1_750))))

    @Test
    fun `mode double mengabaikan satu pinch dan jeda yang terlalu lama`() {
        assertEquals(0, run(PinchMode.DOUBLE, listOf(Hit(1_500))))
        assertEquals(0, run(PinchMode.DOUBLE, listOf(Hit(1_500), Hit(2_200))))
    }

    @Test
    fun `ayunan tangan dan benturan tanpa putaran diabaikan`() {
        for (mode in listOf(PinchMode.SINGLE, PinchMode.DOUBLE)) {
            assertEquals(0, run(mode, emptyList(), sway = 3f))
            assertEquals(0, run(mode, listOf(Hit(1_500, force = 12f, twist = 0.01f), Hit(1_750, force = 12f, twist = 0.01f))))
        }
    }

    @Test
    fun `sentuhan yang dilaporkan sesudah hentakan membatalkannya`() =
        assertEquals(0, run(PinchMode.SINGLE, listOf(Hit(1_500)), touches = listOf(1_540)))

    @Test
    fun `hentakan selama jam bergetar diabaikan`() {
        val hits = listOf(Hit(1_500), Hit(1_750))
        assertEquals(0, run(PinchMode.DOUBLE, hits, vibrations = listOf(1_400 to 300)))
        assertEquals(1, run(PinchMode.DOUBLE, hits, vibrations = listOf(500 to 300)))
    }

    @Test
    fun `sensitivitas menentukan pinch yang lemah`() {
        val weak = listOf(Hit(1_500, force = 2.1f))
        assertEquals(
            listOf(0, 1, 1),
            listOf(PinchSensitivity.LOW, PinchSensitivity.MEDIUM, PinchSensitivity.HIGH).map { run(PinchMode.SINGLE, weak, it) },
        )
    }

    @Test
    fun `double pinch yang lembut dikenali di Sedang, tidak di Rendah`() {
        val soft = listOf(Hit(1_500, force = 2f), Hit(1_720, force = 2.7f))
        assertEquals(1, run(PinchMode.DOUBLE, soft))
        assertEquals(0, run(PinchMode.DOUBLE, soft, PinchSensitivity.LOW))
    }

    @Test
    fun `double pinch cepat tiap 900 ms dihitung semua`() =
        assertEquals(4, run(PinchMode.DOUBLE, (0..3).flatMap { listOf(Hit(1_000 + it * 900), Hit(1_200 + it * 900)) }, lengthMs = 5_000))

    @Test
    fun `mode mati tidak menghitung`() = assertEquals(0, run(PinchMode.OFF, listOf(Hit(1_500), Hit(1_750))))
}
