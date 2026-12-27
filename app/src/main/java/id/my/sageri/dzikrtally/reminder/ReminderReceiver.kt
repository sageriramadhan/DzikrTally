package id.my.sageri.dzikrtally.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.my.sageri.dzikrtally.DzikrTallyApplication

/** Jam pengingat tiba, atau alarmnya perlu dipasang ulang: jam menyala lagi, waktunya diubah, atau aplikasi diperbarui. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        // Hanya alarm yang tidak membawa action.
        val alarm = if (intent.action == null) intent.dzikirAlarm() else null
        (context.applicationContext as DzikrTallyApplication).onReminder(alarm, intent.action == Intent.ACTION_TIMEZONE_CHANGED)
            .invokeOnCompletion { pending.finish() }
    }
}
