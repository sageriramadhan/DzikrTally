package id.my.sageri.dzikrtally

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Penjaga sederhana agar data/dzikir.json tidak berubah tanpa sengaja. */
class DzikirDataFileTest {
    private val json = File("../data/dzikir.json").readText()

    @Test
    fun `ada sepuluh dzikir dengan target 1 sampai 999`() {
        val targets = Regex("\"target_awal\":\\s*(\\d+)").findAll(json)
            .map { it.groupValues[1].toInt() }.toList()
        assertEquals(10, targets.size)
        assertTrue(targets.all { it in 1..999 })
    }
}
