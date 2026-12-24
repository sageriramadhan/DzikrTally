package id.my.sageri.dzikrtally.recorder

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import java.io.BufferedWriter
import java.io.File
import java.io.IOException

/** 100 sampel per detik, batas sensor di jam. SENSOR_DELAY_FASTEST ditolak tanpa izin tambahan. */
private const val SAMPLE_PERIOD_US = 10_000

/** Sampel paling sedikit agar rekaman dianggap berhasil. */
private const val MIN_SAMPLES = 500

/**
 * Menulis akselerometer (a), giroskop (g), dan kejadian (e) ke satu berkas CSV di penyimpanan aplikasi.
 * Semua waktu memakai jam elapsedRealtimeNanos, sama dengan waktu dari sensor.
 */
internal class SensorRecorder(context: Context) : SensorEventListener {
    private val manager = context.getSystemService(SensorManager::class.java)
    private val folder = File(context.filesDir, "rekaman").apply {
        mkdirs()
        // Sisa rekaman yang prosesnya mati di tengah jalan.
        listFiles { file -> file.extension == "part" }?.forEach { it.delete() }
    }
    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private var writer: BufferedWriter? = null
    private var file: File? = null
    private var accelSamples = 0
    private var gyroSamples = 0
    private var broken = false

    fun recorded(): Set<Recording> {
        val names = folder.list().orEmpty().filter { it.endsWith(".csv") }
        return Recording.entries.filter { r -> names.any { it.startsWith("${r.id}__") } }.toSet()
    }

    fun start(recording: Recording): Boolean {
        cancel()
        val sensors = listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE).map { manager.getDefaultSensor(it) ?: return false }
        accelSamples = 0
        gyroSamples = 0
        broken = false
        return try {
            val target = File(folder, "${recording.id}__${System.currentTimeMillis()}.part")
            file = target
            writer = target.bufferedWriter().apply {
                write("# versi=1 sesi=${recording.id} gestur=${recording.gesture} bertanda=${recording.cued} jam=${Build.MODEL} android=${Build.VERSION.SDK_INT}\n")
                write("t_ns,jenis,x,y,z\n")
            }
            val worker = HandlerThread("rekam").also { it.start() }
            thread = worker
            val queue = Handler(worker.looper)
            handler = queue
            // Tanpa penampungan, supaya jeda pengiriman tidak bercampur dengan jeda gerakan.
            sensors.all { manager.registerListener(this, it, SAMPLE_PERIOD_US, 0, queue) }.also { if (!it) cancel() }
        } catch (_: IOException) {
            cancel()
            false
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val kind = if (event.sensor.type == Sensor.TYPE_GYROSCOPE) "g" else "a"
        if (kind == "g") gyroSamples++ else accelSamples++
        write("${event.timestamp},$kind,${event.values[0]},${event.values[1]},${event.values[2]}\n")
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit

    /** Kejadian seperti tanda pinch atau sentuhan layar. */
    fun mark(name: String) {
        val at = SystemClock.elapsedRealtimeNanos()
        handler?.post { write("$at,e,$name,,\n") }
    }

    /** true jika rekaman lengkap dan tersimpan. */
    fun finish(): Boolean {
        stopSensors()
        val source = file
        val saved = source != null && !broken && close() && minOf(accelSamples, gyroSamples) >= MIN_SAMPLES &&
            source.renameTo(File(folder, "${source.nameWithoutExtension}.csv"))
        if (!saved) source?.delete()
        file = null
        return saved
    }

    /** Rekaman yang terputus dibuang, supaya tidak ikut dihitung. */
    fun cancel() {
        stopSensors()
        close()
        file?.delete()
        file = null
    }

    private fun write(line: String) {
        try {
            writer?.write(line)
        } catch (_: IOException) {
            broken = true
        }
    }

    private fun close(): Boolean = try {
        writer?.close()
        true
    } catch (_: IOException) {
        false
    } finally {
        writer = null
    }

    private fun stopSensors() {
        manager.unregisterListener(this)
        // Antrean dihabiskan dulu supaya sampel terakhir tidak hilang.
        thread?.apply {
            quitSafely()
            join()
        }
        thread = null
        handler = null
    }
}
