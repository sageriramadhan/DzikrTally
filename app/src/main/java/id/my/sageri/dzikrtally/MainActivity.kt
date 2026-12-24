package id.my.sageri.dzikrtally

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import id.my.sageri.dzikrtally.ui.DzikrTallyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val session = (application as DzikrTallyApplication).session
        splash.setKeepOnScreenCondition { session.value == null }
        setContent {
            val loaded by session.collectAsState()
            loaded?.let { DzikrTallyApp(it) }
        }
    }
}
