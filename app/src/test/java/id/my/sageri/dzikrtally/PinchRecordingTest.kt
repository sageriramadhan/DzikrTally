package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.PinchDetector
import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSensitivity
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Mengukur akurasi dengan rekaman asli di folder rekaman/. Folder itu tidak ikut Git,
 * jadi tes ini dilewati di komputer lain.
 */
class PinchRecordingTest {
    private val folder = File("../rekaman")

    private class Session(val lines: List<List<String>>) {
        val start = lines.first { it[1] == "a" }[0].toLong()
        fun seconds(row: List<String>) = (row[0].toLong() - start) / 1e9
        val cues = lines.filter { it[1] == "e" && it[2] == "tanda" }.map(::seconds)
    }

    private fun load(id: String) = folder.listFiles()!!.filter { it.name.startsWith("${id}__") && it.extension == "csv" }
        .maxBy { it.name }.readLines().filter { it.first().isDigit() }.map { it.split(',') }
        .sortedBy { it[0].toLong() }.let(::Session)

    /** Waktu tiap pinch yang dikenali, dalam detik sejak rekaman dimulai. */
    private fun detect(session: Session, mode: PinchMode, sensitivity: PinchSensitivity): List<Double> {
        val detector = PinchDetector(mode, sensitivity)
        return session.lines.filter { row ->
            val time = row[0].toLong()
            when (row[1]) {
                "g" -> { detector.onGyro(row[2].toFloat(), row[3].toFloat(), row[4].toFloat()); false }
                "a" -> detector.onAccel(time, row[2].toFloat(), row[3].toFloat(), row[4].toFloat())
                else -> { if (row[2] == "sentuh" || row[2] == "lepas") detector.disturb(time); false }
            }
        }.map(session::seconds).filter { it > 3.0 }
    }

    /** Terdeteksi dan kelebihan. Tanpa tanda, hanya jumlahnya yang bisa dibandingkan dengan 25. */
    private fun score(session: Session, found: List<Double>): Pair<Int, Int> {
        if (session.cues.isEmpty()) return minOf(found.size, 25) to maxOf(found.size - 25, 0)
        val hit = session.cues.count { cue -> found.any { it - cue in -0.2..1.6 } }
        return hit to found.size - hit
    }

    @Test
    fun `akurasi dengan rekaman asli`() {
        assumeTrue("Tidak ada rekaman", folder.list().orEmpty().any { it.endsWith(".csv") })
        val sessions = (listOf("single", "double").flatMap { g -> (1..4).map { "${g}_$it" } } + NORMAL).associateWith(::load)
        for (mode in listOf(PinchMode.SINGLE, PinchMode.DOUBLE)) for (sensitivity in PinchSensitivity.entries) {
            val name = mode.name.lowercase()
            val scores = (1..4).map { "${name}_$it" }.associateWith { score(sessions.getValue(it), detect(sessions.getValue(it), mode, sensitivity)) }
            val normal = NORMAL.associateWith { detect(sessions.getValue(it), mode, sensitivity) }
            println("HASIL $mode $sensitivity terdeteksi ${scores.values.sumOf { it.first }}/100 kelebihan ${scores.values.sumOf { it.second }} $scores")
            println("      salah hitung 10 menit: ${normal.values.sumOf { it.size }}, menit kedua saja: ${normal.values.sumOf { n -> n.count { it >= 63 } }} ${normal.mapValues { it.value.size }}")
            if (mode == PinchMode.DOUBLE && sensitivity == PinchSensitivity.MEDIUM) {
                assertTrue(scores.values.sumOf { it.first } >= 95)
                assertTrue(normal.values.sumOf { it.size } <= 1)
            }
        }
    }

    private companion object {
        val NORMAL = listOf("biasa_1_diam", "biasa_2_jalan", "biasa_3_ketik", "biasa_4_layar", "biasa_5_tangan")
    }
}
