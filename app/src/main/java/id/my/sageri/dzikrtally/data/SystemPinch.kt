package id.my.sageri.dzikrtally.data

import android.content.Context
import android.util.Log
import android.view.Window
import com.google.wear.Sdk
import com.google.wear.input.GestureEvent
import com.google.wear.input.GestureInputManager
import java.util.function.Consumer
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Double pinch bawaan Google (Wear OS 7, jam tertentu). Dipakai dari thread utama saja. */
class SystemPinch(private val context: Context) {
    private val manager by lazy {
        attempt {
            if (Sdk.hasApiFeature(Sdk.FEATURE_WEAR_GESTURE_DETECTION)) Sdk.getWearManager(context, GestureInputManager::class.java)
            else null
        }
    }
    private val _ready = MutableStateFlow(false)

    /** Didukung jam dan menyala di pengaturannya. */
    val ready: StateFlow<Boolean> = _ready

    /** Dipanggil setiap kali aplikasi kembali ke depan, karena pengaturan jam bisa berubah di luar aplikasi. */
    fun refresh() {
        _ready.value = attempt {
            manager?.run {
                isActionSupported(GestureEvent.ACTION_PRIMARY) && isActionEnabled(GestureEvent.ACTION_PRIMARY) &&
                    getGestureForAction(GestureEvent.ACTION_PRIMARY) == GestureEvent.GESTURE_DOUBLE_PINCH
            }
        } == true
    }

    /** Mendengarkan selama fungsi ini berjalan. Jika gagal, [ready] menjadi false dan pendeteksi sendiri mengambil alih. */
    suspend fun listen(window: Window, onPinch: () -> Unit) {
        val manager = manager ?: return
        val listener = Consumer<GestureEvent> { onPinch() }
        val added = attempt {
            manager.addGestureEventListener(intArrayOf(GestureEvent.ACTION_PRIMARY), window, context.mainExecutor, listener)
            true
        }
        if (added != true) {
            _ready.value = false
            return
        }
        try {
            awaitCancellation()
        } finally {
            attempt { manager.removeGestureEventListener(listener) }
        }
    }

    /** Pustaka jam bisa tidak ada atau lebih lama dari yang diharapkan. Itu berarti tidak didukung, bukan crash. */
    private fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (e: LinkageError) {
        unavailable(e)
    } catch (e: RuntimeException) {
        unavailable(e)
    }

    private fun unavailable(e: Throwable): Nothing? {
        Log.w("SystemPinch", "Gestur jam tidak tersedia", e)
        return null
    }
}
