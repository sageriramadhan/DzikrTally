package id.my.sageri.dzikrtally

import android.os.Bundle
import android.os.SystemClock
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
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.ui.DzikrTallyApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Kecerahan jendela di mode redup, dari 0 sampai 1. */
private const val DIM_BRIGHTNESS = 0.1f

class MainActivity : ComponentActivity() {
    private val flow get() = (application as DzikrTallyApplication).flow

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { flow.value == null }
        lifecycleScope.launch {
            val loaded = flow.filterNotNull().first()
            repeatOnLifecycle(Lifecycle.State.STARTED) { drive(loaded) }
        }
        setContent {
            val loaded by flow.collectAsState()
            loaded?.let { DzikrTallyApp(it) }
        }
    }

    override fun onStop() {
        flow.value?.onStop()
        super.onStop()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        flow.value?.onUserInteraction()
    }

    private suspend fun drive(flow: SessionFlow) {
        flow.onStart()
        flow.state.collectLatest { state ->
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
                if (state.phase == Phase.Dim) DIM_BRIGHTNESS
                else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
    }
}
