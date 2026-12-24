package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TextScale
import id.my.sageri.dzikrtally.ui.CounterLayout
import id.my.sageri.dzikrtally.ui.readingScale
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterLayoutTest {
    private val layouts = (0..3).map(::CounterLayout)

    @Test
    fun `tombol dan angka membesar sesuai jumlah teks yang disembunyikan`() {
        layouts.zipWithNext { less, more ->
            assertTrue(more.button > less.button)
            assertTrue(more.countSize(0, 0) > less.countSize(0, 0))
        }
    }

    @Test
    fun `tombol tidak menyentuh cincin`() {
        val ringInside = 199.0
        layouts.forEach {
            val radius = it.button / 2.0
            val farthest = hypot(radius + it.buttonGap / 2.0, it.buttonTop + radius - 216) + radius
            assertTrue("$farthest", farthest < ringInside - 4)
        }
    }

    @Test
    fun `bacaan, angka, dan target selalu muat di atas tombol`() {
        for (layout in layouts.drop(1)) for (text in 0..140 step 10) for (count in listOf(0, 1_000, 10_000)) {
            val line = CounterLayout.sizeToLine(layout.countSize(text, count))
            assertTrue(text + line + CounterLayout.TARGET_LINE <= layout.contentHeight)
        }
    }

    @Test
    fun `jumlah teks yang disembunyikan dihitung dari pengaturan`() {
        val hide = TextScale.HIDDEN
        assertEquals(0, Settings().readingScale().hidden)
        assertEquals(1, Settings(latinSize = hide).readingScale().hidden)
        assertEquals(2, Settings(latinSize = hide, meaningSize = hide).readingScale().hidden)
        assertEquals(3, Settings(arabicSize = hide, latinSize = hide, meaningSize = hide).readingScale().hidden)
    }

    @Test
    fun `bahasa Arab hanya punya teks Arab untuk disembunyikan`() {
        val hide = TextScale.HIDDEN
        assertEquals(0, Settings(language = Language.AR, latinSize = hide).readingScale().hidden)
        assertEquals(3, Settings(language = Language.AR, arabicSize = hide).readingScale().hidden)
    }
}
