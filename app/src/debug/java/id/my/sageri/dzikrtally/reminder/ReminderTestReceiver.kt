package id.my.sageri.dzikrtally.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.domain.DzikirAlarm
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.PrayerTime
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Menguji pengingat dari adb. Tidak ikut versi rilis.
 * Contoh: am broadcast -n PAKET/id.my.sageri.dzikrtally.reminder.ReminderTestReceiver --es jam 12.30,18.30
 * Tambahkan --ez kini true untuk langsung memunculkan pengingat. Sambutan dianggap selesai.
 * --es setelah DZUHUR menganggap Dzuhur masuk 20 menit yang lalu, atau --ei sejak 5 untuk 5 detik yang lalu.
 * --ez alarm true memasang alarm sungguhan 5 detik lagi, dengan toleransi 10 menit seperti aslinya.
 * --es bahasa ar mengganti bahasa, dan --ez tanya true menampilkan lagi pertanyaan pengingat.
 * --ei zona 60 menganggap lokasi terakhir didapat di zona yang berselisih 60 menit, dan 0 mengembalikannya.
 */
class ReminderTestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as DzikrTallyApplication
        val times = intent.getStringExtra("jam").orEmpty().split(",").filter { it.isNotBlank() }
            .map { it.substringBefore(".").toInt() * 60 + it.substringAfter(".").toInt() }
        val shift = intent.getIntExtra("zona", -1)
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
                    location = old.location?.let {
                        if (shift < 0) it else it.copy(offsetMinutes = ZonedDateTime.now().offset.totalSeconds / 60 + shift)
                    },
                    language = Language.entries.find { it.tag == intent.getStringExtra("bahasa") } ?: old.language,
                ),
            )
            if (shift >= 0) app.onReminder(null, zoneChanged = true).join()
            val now = System.currentTimeMillis()
            val after = PrayerTime.entries.find { it.name == intent.getStringExtra("setelah") }
            val since = now - intent.getIntExtra("sejak", 1_200) * 1_000L
            if (intent.getBooleanExtra("kini", false)) app.onReminder(DzikirAlarm(now - 1_000, now + 3_600_000, after, since)).join()
            if (intent.getBooleanExtra("alarm", false)) app.setDzikirAlarm(DzikirAlarm(now + 5_000, now + 3_600_000, after, since))
        }.invokeOnCompletion { pending.finish() }
    }
}
