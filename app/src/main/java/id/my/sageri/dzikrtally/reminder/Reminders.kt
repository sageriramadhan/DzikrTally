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
import id.my.sageri.dzikrtally.domain.DzikirAlarm
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.Reminder
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.alertPlace
import id.my.sageri.dzikrtally.domain.nextDzikir
import id.my.sageri.dzikrtally.glance.localized
import id.my.sageri.dzikrtally.ui.label
import id.my.sageri.dzikrtally.ui.nameOf
import id.my.sageri.dzikrtally.ui.theme.schemeOf
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val CHANNEL = "reminder"
private const val EXTRA_AT = "at"
private const val EXTRA_UNTIL = "until"
private const val EXTRA_AFTER = "after"
private const val EXTRA_SINCE = "since"

private val Context.notifications get() = getSystemService(NotificationManager::class.java)

private val scheduling = Mutex()

/**
 * Memasang ulang alarm dzikir dan alarm waktu sholat, masing-masing hanya yang berikutnya.
 * Tidak dipanggil saat proses baru dimulai, karena alarm yang sedang tertunda akan ikut terganti.
 */
internal suspend fun DzikrTallyApplication.scheduleReminders(zoneChanged: Boolean = false) = scheduling.withLock {
    // Dibaca di dalam kunci, supaya perubahan terakhir yang menang.
    val settings = settings.value
    val now = ZonedDateTime.now()
    val place = if (settings.reminder || settings.prayerAlert) locations.cities().alertPlace(settings, now.offset.totalSeconds / 60) else null
    setDzikirAlarm(nextDzikir(settings, place, now))
    schedulePrayerAlert(settings, place, now, zoneChanged)
}

/** Waktunya boleh meleset 10 menit supaya jam lebih jarang dibangunkan. */
internal fun Context.setDzikirAlarm(alarm: DzikirAlarm?) {
    val alarms = getSystemService(AlarmManager::class.java)
    val intent = Intent(this, ReminderReceiver::class.java)
    if (alarm != null) intent.putExtra(EXTRA_AT, alarm.at).putExtra(EXTRA_UNTIL, alarm.until)
        .putExtra(EXTRA_AFTER, alarm.after?.name).putExtra(EXTRA_SINCE, alarm.since)
    val pending = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    if (alarm == null) alarms.cancel(pending)
    else alarms.setWindow(AlarmManager.RTC_WAKEUP, alarm.at, Duration.ofMinutes(10).toMillis(), pending)
}

internal fun Intent.dzikirAlarm() = DzikirAlarm(
    getLongExtra(EXTRA_AT, 0), getLongExtra(EXTRA_UNTIL, 0),
    PrayerTime.entries.find { it.name == getStringExtra(EXTRA_AFTER) }, getLongExtra(EXTRA_SINCE, 0),
)

internal suspend fun DzikrTallyApplication.remind(alarm: DzikirAlarm) {
    val session = flow.filterNotNull().first().session
    val settings = settings.value
    val now = System.currentTimeMillis()
    // Selama aplikasi terbuka, pengguna sedang berdzikir dan tidak perlu diingatkan.
    if (!settings.reminder || !settings.welcomed || appVisible || !alarm.isDue(now)) return
    val state = session.state.value
    val reminder = Reminder.of(state, session.target(state.activeId, state), LocalDate.now().toEpochDay(), alarm) ?: return
    showReminder(reminder, settings, Duration.ofMillis(alarm.until - now))
}

/** Hilang sendiri setelah [lifetime], karena isinya tidak berlaku lagi. */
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
        is Reminder.NotYet -> {
            body = reminder.after?.let { text.getString(R.string.reminder_after, text.getString(it.label)) }
                ?: text.getString(R.string.today_empty).replace('\n', ' ')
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
    cancelPrayerPopup()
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
internal fun Context.cancelReminder() =
    notifications.activeNotifications.filter { it.notification.channelId == CHANNEL }.forEach { notifications.cancel(it.id) }
