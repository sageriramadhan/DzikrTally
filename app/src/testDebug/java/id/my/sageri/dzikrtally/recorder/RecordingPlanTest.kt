package id.my.sageri.dzikrtally.recorder

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingPlanTest {
    @Test
    fun `contoh sesuai target yang disepakati`() {
        for (gesture in listOf(Gesture.SINGLE, Gesture.DOUBLE)) {
            assertEquals(100, Recording.entries.count { it.gesture == gesture } * PINCHES)
        }
        assertEquals(10 * 60_000L, Recording.entries.count { it.gesture == Gesture.NONE } * NORMAL_MS)
    }

    @Test
    fun `nama sesi tidak saling menjadi awalan`() {
        val ids = Recording.entries.map { "${it.id}__" }
        ids.forEach { id -> assertEquals(1, ids.count { it.startsWith(id) }) }
    }

    @Test
    fun `jeda antartanda cukup panjang dan tidak tetap`() {
        val gaps = Recording.DOUBLE_1.cueGaps(Random(1))
        assertEquals(PINCHES, gaps.size)
        assertTrue(gaps.all { it > CUE_MS + 1_000 })
        assertTrue(gaps.distinct().size > PINCHES / 2)
    }
}
