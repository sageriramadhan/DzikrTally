package id.my.sageri.dzikrtally.prayer

import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.location.LocationRequest
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** Membandingkan beberapa cara meminta lokasi satu per satu, masing-masing paling lama 30 detik. */
@RequiresApi(Build.VERSION_CODES.S)
@RequiresPermission("android.permission.ACCESS_COARSE_LOCATION")
internal suspend fun Context.compareLocation(onStep: (String) -> Unit) {
    val manager = getSystemService(LocationManager::class.java)
    listOf(
        Triple("jaringan_hemat", LocationManager.NETWORK_PROVIDER, LocationRequest.QUALITY_LOW_POWER),
        Triple("jaringan_teliti", LocationManager.NETWORK_PROVIDER, LocationRequest.QUALITY_HIGH_ACCURACY),
        Triple("gabungan_seimbang", LocationManager.FUSED_PROVIDER, LocationRequest.QUALITY_BALANCED_POWER_ACCURACY),
        Triple("gabungan_teliti", LocationManager.FUSED_PROVIDER, LocationRequest.QUALITY_HIGH_ACCURACY),
    ).forEach { (name, provider, quality) ->
        onStep(name)
        val lastAge = manager.getLastKnownLocation(provider)?.let { (System.currentTimeMillis() - it.time) / 1_000 }
        val start = SystemClock.elapsedRealtime()
        val request = LocationRequest.Builder(0).setQuality(quality).setDurationMillis(30_000).build()
        val found = withTimeoutOrNull(30_000) {
            suspendCancellableCoroutine<Location?> { waiting ->
                val cancel = CancellationSignal()
                waiting.invokeOnCancellation { cancel.cancel() }
                manager.getCurrentLocation(provider, request, cancel, mainExecutor) { if (waiting.isActive) waiting.resume(it) }
            }
        }
        val age = found?.let { (System.currentTimeMillis() - it.time) / 1_000 }
        writeTrial("banding", name, "terakhir=$lastAge", "detik=${(SystemClock.elapsedRealtime() - start) / 1_000.0}", "umur=$age", "teliti=${found?.accuracy?.toInt()}")
    }
}
