package id.my.sageri.dzikrtally

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import id.my.sageri.dzikrtally.domain.FlowState
import id.my.sageri.dzikrtally.domain.Phase
import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSource
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.domain.pinchSource
import id.my.sageri.dzikrtally.reminder.cancelReminder
import id.my.sageri.dzikrtally.ui.DzikrTallyApp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val app get() = application as DzikrTallyApplication
    private val flow get() = app.flow

    /** Dibuka dari pengingat, jadi pertanyaan lanjut sesi sudah terjawab. */
    private val resumeSession = MutableStateFlow(false)

    /** Dibuka dari pemberitahuan zona waktu, jadi langsung ke Jadwal. */
    private val openPrayer = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { flow.value == null }
        if (savedInstanceState == null) {
            resumeSession.value = intent.getBooleanExtra(EXTRA_RESUME, false)
            openPrayer.value = intent.getBooleanExtra(EXTRA_PRAYER, false)
        }
        lifecycleScope.launch {
            val loaded = flow.filterNotNull().first()
            repeatOnLifecycle(Lifecycle.State.STARTED) { drive(loaded) }
        }
        lifecycleScope.launch {
            val loaded = flow.filterNotNull().first()
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                app.systemPinch.refresh()
                listenForPinch(loaded)
            }
        }
        setContent {
            val loaded by flow.collectAsState()
            loaded?.let { DzikrTallyApp(it, app.settings, app.systemPinch.ready, app.locations, openPrayer, app::changeSettings) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_RESUME, false)) resumeSession.value = true
        if (intent.getBooleanExtra(EXTRA_PRAYER, false)) openPrayer.value = true
    }

    override fun onStart() {
        super.onStart()
        app.appVisible = true
        cancelReminder()
    }

    override fun onStop() {
        flow.value?.onStop()
        app.appVisible = false
        app.refreshGlances()
        // Alarm hilang jika aplikasi pernah dihentikan paksa.
        app.onReminder(alarm = null)
        super.onStop()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        flow.value?.onUserInteraction()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_UP) app.pinchSensor.disturb()
        return super.dispatchTouchEvent(event)
    }

    /** Pinch hanya didengarkan jika dinyalakan dan layar yang tampil menerimanya. */
    private suspend fun listenForPinch(flow: SessionFlow) =
        combine(flow.acceptsPinch, app.settings, app.systemPinch.ready) { accepts, settings, systemReady ->
            val mode = if (accepts) settings.pinch else PinchMode.OFF
            Triple(pinchSource(mode, systemReady), mode, settings.pinchSensitivity)
        }.distinctUntilChanged().collectLatest { (source, mode, sensitivity) ->
            when (source) {
                PinchSource.NONE -> Unit
                PinchSource.SENSOR -> app.pinchSensor.listen(mode, sensitivity, flow::pinch)
                PinchSource.SYSTEM -> app.systemPinch.listen(window, flow::pinch)
            }
        }

    private suspend fun drive(flow: SessionFlow) = coroutineScope {
        flow.onStart()
        // Permintaan dari pengingat bisa tiba sebelum atau sesudah sesi dimuat.
        launch {
            resumeSession.collect { requested ->
                if (requested) flow.resume()
                resumeSession.value = false
            }
        }
        // Batas waktu yang dipersingkat di Pengaturan harus membatalkan penantian yang lama.
        val idle = app.settings.map { it.idleSeconds }.distinctUntilChanged()
        combine(flow.state, idle) { state, _ -> state }.collectLatest { state ->
            applyScreen(state)
            if (state.phase == Phase.Closed) finish()
            // Ketukan hanya memundurkan tenggat, jadi cukup dihitung ulang setelah menunggu.
            while (true) {
                val deadline = flow.nextDeadline() ?: break
                delay(deadline - SystemClock.elapsedRealtime())
                flow.tick()
            }
        }
    }

    private fun applyScreen(state: FlowState) {
        if (state.active) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply {
            screenBrightness =
                if (state.phase == Phase.Dim) app.settings.value.dimLevel.brightness
                else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
    }

    companion object {
        const val EXTRA_RESUME = "resume"
        const val EXTRA_PRAYER = "prayer"
    }
}
