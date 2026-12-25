package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSource
import id.my.sageri.dzikrtally.domain.pinchSource
import org.junit.Assert.assertEquals
import org.junit.Test

class PinchSourceTest {
    @Test
    fun `pinch mati tidak memakai pendeteksi mana pun`() {
        assertEquals(PinchSource.NONE, pinchSource(PinchMode.OFF, systemReady = true))
        assertEquals(PinchSource.NONE, pinchSource(PinchMode.OFF, systemReady = false))
    }

    @Test
    fun `double memakai gestur jam jika siap`() =
        assertEquals(PinchSource.SYSTEM, pinchSource(PinchMode.DOUBLE, systemReady = true))

    @Test
    fun `double kembali ke pendeteksi sendiri jika gestur jam tidak didukung atau dimatikan`() =
        assertEquals(PinchSource.SENSOR, pinchSource(PinchMode.DOUBLE, systemReady = false))

    @Test
    fun `single selalu memakai pendeteksi sendiri`() {
        assertEquals(PinchSource.SENSOR, pinchSource(PinchMode.SINGLE, systemReady = true))
        assertEquals(PinchSource.SENSOR, pinchSource(PinchMode.SINGLE, systemReady = false))
    }
}
