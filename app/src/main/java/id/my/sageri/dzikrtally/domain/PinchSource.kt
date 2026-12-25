package id.my.sageri.dzikrtally.domain

/** Yang mengenali pinch. Hanya satu yang aktif, supaya satu pinch tidak terhitung dua kali. */
enum class PinchSource { NONE, SYSTEM, SENSOR }

/** [systemReady] berarti jam mendukung double pinch dari Google dan gestur itu menyala di pengaturan jam. */
fun pinchSource(mode: PinchMode, systemReady: Boolean) = when (mode) {
    PinchMode.OFF -> PinchSource.NONE
    // Google hanya menyediakan double pinch.
    PinchMode.SINGLE -> PinchSource.SENSOR
    PinchMode.DOUBLE -> if (systemReady) PinchSource.SYSTEM else PinchSource.SENSOR
}
