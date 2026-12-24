package id.my.sageri.dzikrtally.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import id.my.sageri.dzikrtally.domain.PinchDetector
import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSensitivity
import kotlinx.coroutines.awaitCancellation

/** 100 sampel per detik. Pendeteksi dikalibrasi dengan laju ini, dan tidak memerlukan izin tambahan. */
private const val SAMPLE_PERIOD_US = 10_000

/** Dipakai dari thread utama saja. */
class PinchSensor(context: Context) {
    private val manager = context.getSystemService(SensorManager::class.java)
    private var detector: PinchDetector? = null

    /** Sensor menyala selama fungsi ini berjalan, dan mati begitu dibatalkan. */
    suspend fun listen(mode: PinchMode, sensitivity: PinchSensitivity, onPinch: () -> Unit) {
        val sensors = listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE).map { manager.getDefaultSensor(it) ?: return }
        val current = PinchDetector(mode, sensitivity)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values
                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) current.onGyro(x, y, z)
                else if (current.onAccel(event.timestamp, x, y, z)) onPinch()
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }
        detector = current
        try {
            val handler = Handler(Looper.getMainLooper())
            sensors.forEach { manager.registerListener(listener, it, SAMPLE_PERIOD_US, 0, handler) }
            awaitCancellation()
        } finally {
            manager.unregisterListener(listener)
            if (detector === current) detector = null
        }
    }

    /** Sentuhan layar, atau getaran selama [durationMs], tidak boleh terbaca sebagai pinch. */
    fun disturb(durationMs: Long = 0) {
        detector?.disturb(SystemClock.elapsedRealtimeNanos(), durationMs * 1_000_000)
    }
}
