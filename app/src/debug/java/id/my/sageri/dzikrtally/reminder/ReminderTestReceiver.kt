package id.my.sageri.dzikrtally.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.domain.Language
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Menguji pengingat dari adb. Tidak ikut versi rilis.
 * Contoh: am broadcast -n PAKET/id.my.sageri.dzikrtally.reminder.ReminderTestReceiver --es jam 12.30,18.30
 * Tambahkan --ez kini true untuk langsung memunculkan pengingat. Sambutan dianggap selesai.
 * --es bahasa ar mengganti bahasa, dan --ez tanya true menampilkan lagi pertanyaan pengingat.
 */
class ReminderTestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as DzikrTallyApplication
        val times = intent.getStringExtra("jam").orEmpty().split(",").filter { it.isNotBlank() }
            .map { it.substringBefore(".").toInt() * 60 + it.substringAfter(".").toInt() }
        val pending = goAsync()
        CoroutineScope(Dispatchers.Main).launch {
            app.flow.filterNotNull().first()
            val old = app.settings.value
            app.changeSettings(
                old.copy(
                    welcomed = true,
                    reminder = times.isNotEmpty(),
                    reminderTimes = times.ifEmpty { old.reminderTimes },
                    reminderAsked = !intent.getBooleanExtra("tanya", false),
                    language = Language.entries.find { it.tag == intent.getStringExtra("bahasa") } ?: old.language,
                ),
            )
            if (intent.getBooleanExtra("kini", false)) app.onReminder(LocalDate.now().toEpochDay()).join()
        }.invokeOnCompletion { pending.finish() }
    }
}
