package id.my.sageri.dzikrtally.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import id.my.sageri.dzikrtally.domain.City
import id.my.sageri.dzikrtally.domain.LOCATION_TIMEOUT_MS
import id.my.sageri.dzikrtally.domain.isLocationFresh
import id.my.sageri.dzikrtally.domain.isLocationRecent
import id.my.sageri.dzikrtally.domain.parseCities
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Lokasi perkiraan dari sistem jam, tanpa pustaka Google. Hanya dipanggil saat layarnya terbuka, dan pencariannya
 * berhenti begitu coroutine-nya dibatalkan.
 */
class LocationSource(private val context: Context) {
    private val manager = context.getSystemService(LocationManager::class.java)

    private val cities by lazy { context.assets.open("kota.csv").bufferedReader().use { parseCities(it.readText()) } }

    suspend fun cities(): List<City> = withContext(Dispatchers.IO) { cities }

    /** Lokasi di pengaturan jam menyala. */
    fun enabled() = manager.isLocationEnabled

    fun allowed() = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /**
     * GPS sengaja tidak dipilih, karena paling boros dan ketelitiannya tidak diperlukan. Keduanya dipakai, karena di
     * Galaxy Watch7 penyedia gabungan tidak menjawab saat belum ada lokasi baru, sedangkan jaringan menjawab.
     */
    private fun providers(): List<String> {
        val names = manager.allProviders
        return listOfNotNull(
            LocationManager.NETWORK_PROVIDER,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null,
        ).filter { it in names }
    }

    /** Lokasi terakhir yang sudah diketahui jam jika masih baru, tanpa menyalakan apa pun. */
    fun known(): Location? = last()?.takeIf { isLocationFresh(it.time, System.currentTimeMillis()) }

    fun last(): Location? {
        if (!allowed()) return null
        return try {
            providers().mapNotNull(manager::getLastKnownLocation).maxByOrNull { it.time }
        } catch (_: SecurityException) {
            null // Izinnya dicabut di antara kedua baris di atas.
        }
    }

    /**
     * Lokasi terakhir jika masih sangat baru. Jika tidak, jawaban pertama dari semua penyedia, lalu yang lain
     * dibatalkan. Null jika izinnya ditolak, lokasi jam dimatikan, atau tidak didapat dalam [timeoutMs].
     */
    suspend fun find(timeoutMs: Long = LOCATION_TIMEOUT_MS): Location? {
        if (!allowed() || !enabled()) return null
        last()?.takeIf { isLocationRecent(it.time, System.currentTimeMillis()) }?.let { return it }
        return withTimeoutOrNull(timeoutMs) {
            channelFlow { providers().forEach { launch { request(it)?.let { found -> send(found) } } } }.firstOrNull()
        }
    }

    private suspend fun request(provider: String): Location? = suspendCancellableCoroutine { waiting ->
        val cancel = CancellationSignal()
        waiting.invokeOnCancellation { cancel.cancel() }
        try {
            manager.getCurrentLocation(provider, cancel, context.mainExecutor) { if (waiting.isActive) waiting.resume(it) }
        } catch (_: SecurityException) {
            waiting.resume(null)
        }
    }
}
