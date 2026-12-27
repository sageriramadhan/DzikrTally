package id.my.sageri.dzikrtally.reminder

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.ui.Localized
import id.my.sageri.dzikrtally.ui.PrayerAlertScreen
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme

/** Pengingat waktu sholat satu layar penuh. Terpisah dari penghitung, supaya sesi yang berjalan tidak tersentuh. */
class PrayerAlertActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val alert = intent.prayerAlert() ?: return finish()
        onAlertShown()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val app = application as DzikrTallyApplication
        setContent {
            // Bahasa dan warnanya baru benar setelah data tersimpan selesai dibaca.
            val loaded by app.flow.collectAsState()
            val settings by app.settings.collectAsState()
            if (loaded != null) {
                Localized(settings.language) {
                    DzikrTallyTheme(settings.accent) {
                        PrayerAlertScreen(
                            alert, settings.language,
                            onCheck = {
                                onAlertChecked()
                                finish()
                            },
                            onTimeout = ::finish,
                        )
                    }
                }
            }
        }
    }

    /** Tanpa ini layarnya tertinggal di belakang jika ditutup dengan tombol atau telapak tangan. */
    override fun onStop() {
        super.onStop()
        finish()
    }
}
