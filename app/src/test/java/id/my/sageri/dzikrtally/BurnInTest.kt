package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.BurnIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BurnInTest {
    @Test
    fun `semua posisi terpakai bergiliran`() {
        val seen = BurnIn.SHIFTS.indices.map { BurnIn.shiftAt(it * BurnIn.INTERVAL_MS) }
        assertEquals(BurnIn.SHIFTS, seen)
        assertEquals(seen.first(), BurnIn.shiftAt(BurnIn.SHIFTS.size * BurnIn.INTERVAL_MS))
    }

    @Test
    fun `masuk mode redup sebentar-sebentar tetap memakai semua posisi`() {
        val seen = (0L until 160_000L step 5_000L).map(BurnIn::shiftAt).toSet()
        assertEquals(BurnIn.SHIFTS.toSet(), seen)
    }

    @Test
    fun `menunggu tepat sampai posisi berikutnya`() {
        val now = 47_300L
        val wait = BurnIn.untilNext(now)
        assertEquals(BurnIn.shiftAt(now), BurnIn.shiftAt(now + wait - 1))
        assertNotEquals(BurnIn.shiftAt(now), BurnIn.shiftAt(now + wait))
    }
}
