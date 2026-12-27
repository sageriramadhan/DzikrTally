package id.my.sageri.dzikrtally.reminder

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.compose.ui.graphics.toArgb
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.MainActivity
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Reminder
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.nextReminder
import id.my.sageri.dzikrtally.glance.localized
import id.my.sageri.dzikrtally.glance.startOfDayMillis
import id.my.sageri.dzikrtally.ui.nameOf
import id.my.sageri.dzikrtally.ui.theme.schemeOf
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

private const val CHANNEL = "reminder"
internal const val EXTRA_DAY = "day"

private val Context.notifications get() = getSystemService(NotificationManager::class.java)

/**
 * Memasang alarm untuk jam pengingat berikutnya, atau membatalkannya jika pengingat mati.
 * Tidak dipanggil saat proses baru dimulai, karena alarm yang sedang tertunda akan ikut terganti.
 * Waktunya boleh meleset 10 menit supaya jam tidak memerlukan izin alarm tepat waktu.
 */
internal fun Context.scheduleReminder(settings: Settings) {
    val alarms = getSystemService(AlarmManager::class.java)
    val next = if (settings.reminder) nextReminder(ZonedDateTime.now(), settings.reminderTimes) else null
    val intent = PendingIntent.getBroadcast(
        this,
        0,
        Intent(this, ReminderReceiver::class.java).putExtra(EXTRA_DAY, next?.toLocalDate()?.toEpochDay()),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    if (next == null) alarms.cancel(intent)
    else alarms.setWindow(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), Duration.ofMinutes(10).toMillis(), intent)
}

/** [day] adalah tanggal alarmnya. Alarm yang baru tiba esok harinya tidak ditampilkan. */
internal suspend fun DzikrTallyApplication.remind(day: Long) {
    val session = flow.filterNotNull().first().session
    val settings = settings.value
    val today = LocalDate.now().toEpochDay()
    // Selama aplikasi terbuka, pengguna sedang berdzikir dan tidak perlu diingatkan.
    if (!settings.reminder || !settings.welcomed || appVisible || day != today) return
    val state = session.state.value
    val reminder = Reminder.of(state, session.target(state.activeId, state), today) ?: return
    showReminder(reminder, settings, Duration.ofMillis(startOfDayMillis(today + 1) - System.currentTimeMillis()))
}

/** Hilang sendiri setelah [lifetime], karena isinya hanya berlaku hari ini. */
private fun Context.showReminder(reminder: Reminder, settings: Settings, lifetime: Duration) {
    if (!notifications.areNotificationsEnabled()) return
    val text = localized(settings.language)
    notifications.createNotificationChannel(
        NotificationChannel(CHANNEL, text.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_HIGH)
            .apply { enableVibration(true) },
    )
    val body: String
    val action: String
    when (reminder) {
        Reminder.NotYet -> {
            body = text.getString(R.string.today_empty).replace('\n', ' ')
            action = text.getString(R.string.reminder_start)
        }
        is Reminder.Continue -> {
            body = text.getString(R.string.reminder_continue, text.getString(nameOf(reminder.id)), reminder.count, reminder.target)
            action = text.getString(R.string.resume_session)
        }
    }
    val open = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(MainActivity.EXTRA_RESUME, reminder is Reminder.Continue),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    // Pengingat siang yang belum dibuka diganti, dan nomornya baru supaya tidak dianggap pembaruan diam-diam.
    cancelReminder()
    notifications.notify(
        (System.currentTimeMillis() / 1_000).toInt(),
        Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_dzal)
            .setColor(schemeOf(settings.accent).primary.toArgb())
            // Judul dipotong jam setelah satu baris, jadi kalimatnya ada di isi.
            .setContentTitle(text.getString(R.string.reminder_channel))
            .setContentText(body)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_dzal), action, open).build())
            .setAutoCancel(true)
            .setLocalOnly(true)
            .setTimeoutAfter(lifetime.toMillis())
            .build(),
    )
}

/** Isinya tidak berlaku lagi begitu aplikasi dibuka. */
internal fun Context.cancelReminder() = notifications.cancelAll()
