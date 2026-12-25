package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.SheetRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SheetRuleTest {
    @Test
    fun `geseran pendek tidak membuka daftar`() = assertFalse(SheetRule.opens(wasOpen = false, fraction = 0.2f, velocity = 0f))

    @Test
    fun `geseran cukup jauh membuka daftar tanpa sentakan`() =
        assertTrue(SheetRule.opens(wasOpen = false, fraction = 0.25f, velocity = 0f))

    @Test
    fun `sentakan pendek membuka daftar`() = assertTrue(SheetRule.opens(wasOpen = false, fraction = 0.05f, velocity = 1.5f))

    @Test
    fun `membalik arah membatalkan pembukaan`() = assertFalse(SheetRule.opens(wasOpen = false, fraction = 0.6f, velocity = -1.5f))

    @Test
    fun `tarikan turun pendek membiarkan daftar terbuka`() =
        assertTrue(SheetRule.opens(wasOpen = true, fraction = 0.9f, velocity = 0f))

    @Test
    fun `tarikan turun cukup jauh atau disentak menutup daftar`() {
        assertFalse(SheetRule.opens(wasOpen = true, fraction = 0.7f, velocity = 0f))
        assertFalse(SheetRule.opens(wasOpen = true, fraction = 0.95f, velocity = -1.5f))
    }
}
