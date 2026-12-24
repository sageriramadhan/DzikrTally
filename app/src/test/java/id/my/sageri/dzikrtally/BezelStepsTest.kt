package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.BezelSteps
import org.junit.Assert.assertEquals
import org.junit.Test

class BezelStepsTest {
    private val bezel = BezelSteps(50f)

    @Test
    fun `satu putaran kecil mengubah satu`() {
        assertEquals(1, bezel.turn(136f))
        assertEquals(-1, bezel.turn(-136f))
    }

    @Test
    fun `putaran sangat besar tetap satu langkah`() {
        assertEquals(1, bezel.turn(5_000f))
        assertEquals(0, bezel.turn(10f))
    }

    @Test
    fun `putaran halus dikumpulkan`() {
        assertEquals(listOf(0, 0, 1, 0), List(4) { bezel.turn(20f) })
    }

    @Test
    fun `berbalik arah tidak membawa sisa putaran`() {
        assertEquals(0, bezel.turn(40f))
        assertEquals(0, bezel.turn(-20f))
        assertEquals(0, bezel.turn(-20f))
        assertEquals(-1, bezel.turn(-20f))
    }
}
