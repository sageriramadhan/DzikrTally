package id.my.sageri.dzikrtally.reminder

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.ui.graphics.toArgb
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.MainActivity
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.PrayerAlert
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.SchedulePlace
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.movedZone
import id.my.sageri.dzikrtally.domain.nextAlert
import id.my.sageri.dzikrtally.domain.timeText
import id.my.sageri.dzikrtally.glance.localized
import id.my.sageri.dzikrtally.ui.label
import id.my.sageri.dzikrtally.ui.theme.schemeOf
import java.time.ZonedDateTime
import kotlin.coroutines.resume
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val CHANNEL = "prayer"

// Nomor pengingat dzikir berupa waktu dalam detik, jadi tidak bertabrakan dengan angka kecil ini.
private const val POPUP = 1
private const val FULL_SCREEN = 2
private const val ZONE = 3

/** Getaran bawaan jam untuk notifikasi sekitar 650 ms. Empat getaran menyusul, jadi totalnya lima. */
private const val SYSTEM_BUZZ_MS = 1_050L
private val FOUR_BUZZES = LongArray(8) { if (it == 0) 0 else 400 }

/** Batas menunggu layar dinyalakan. Sistem memberi receiver paling lama 10 detik. */
private const val WINDOW_MS = 9_000L
private const val SCREEN_CHECK_MS = 100L

/** Popup harus sudah terlihat sebelum layar penuh diizinkan. Jika masih terlalu cepat, dicoba lagi. */
private const val POPUP_MS = 250L
private const val RETRY_MS = 400L
private const val TRIES = 4
private const val WORN_TIMEOUT_MS = 500L

private const val EXTRA_TIME = "time"
private const val EXTRA_CITY = "city"
private const val EXTRA_MINUTES = "minutes"
private const val EXTRA_AT = "at"
private const val EXTRA_UNTIL = "until"

/** Layar bercincin sudah tampil, atau sudah ditutup pengguna, untuk pengingat yang sedang berjalan. */
@Volatile
private var shown = false

@Volatile
private var closed = false

private val Context.notifications get() = getSystemService(NotificationManager::class.java)

internal fun Intent.putAlert(alert: PrayerAlert): Intent = putExtra(EXTRA_TIME, alert.time.name).putExtra(EXTRA_CITY, alert.city)
    .putExtra(EXTRA_MINUTES, alert.minutes).putExtra(EXTRA_AT, alert.at).putExtra(EXTRA_UNTIL, alert.until)

internal fun Intent.prayerAlert(): PrayerAlert? {
    val time = PrayerTime.entries.find { it.name == getStringExtra(EXTRA_TIME) } ?: return null
    return PrayerAlert(
        time, getStringExtra(EXTRA_CITY).orEmpty(), getIntExtra(EXTRA_MINUTES, 0), getLongExtra(EXTRA_AT, 0), getLongExtra(EXTRA_UNTIL, 0),
    )
}

/** Hanya menerima alarm waktu sholat. Pemasangan ulangnya ditangani [ReminderReceiver]. */
class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alert = intent.prayerAlert() ?: return
        val pending = goAsync()
        (context.applicationContext as DzikrTallyApplication).onPrayerAlarm(alert).invokeOnCompletion { pending.finish() }
    }
}

/** Memasang alarm untuk satu waktu sholat berikutnya, atau membatalkannya jika pengingat mati atau [place] belum jelas. */
internal fun Context.schedulePrayerAlert(settings: Settings, place: SchedulePlace?, now: ZonedDateTime, zoneChanged: Boolean) {
    setPrayerAlarm(if (settings.prayerAlert && place != null) nextAlert(place, settings.prayerAlertTimes, now) else null)
    if (!settings.prayerAlert || !settings.movedZone(now.offset.totalSeconds / 60)) notifications.cancel(ZONE)
    else if (zoneChanged) showZoneNotice(settings)
}

/** Pengingat dzikir menggantikannya, supaya notifikasinya tidak menumpuk. */
internal fun Context.cancelPrayerPopup() = notifications.cancel(POPUP)

internal fun Context.setPrayerAlarm(alert: PrayerAlert?) {
    val alarms = getSystemService(AlarmManager::class.java)
    val intent = Intent(this, PrayerAlarmReceiver::class.java)
    if (alert != null) intent.putAlert(alert)
    val pending = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    when {
        alert == null -> alarms.cancel(pending)
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms() ->
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alert.at, pending)
        else -> alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alert.at, pending)
    }
}

/**
 * Popup biasa tampil lebih dulu, lalu layar bercincin menyusul begitu layar dinyalakan. Jam menolak membuka layar penuh
 * dari layar mati, dan hanya mengizinkannya selama penampil notifikasinya terlihat. Jika tetap ditolak, popupnya masih ada
 * dan membuka layar yang sama saat diketuk.
 */
internal suspend fun DzikrTallyApplication.alertPrayer(alert: PrayerAlert) {
    flow.filterNotNull().first()
    val settings = settings.value
    val now = System.currentTimeMillis()
    if (!settings.prayerAlert || !alert.isDue(now) || !notifications.areNotificationsEnabled()) return
    val text = localized(settings.language)
    val open = PendingIntent.getActivity(
        this, 0, Intent(this, PrayerAlertActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putAlert(alert),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    fun popup() = builder(text, settings)
        .setContentTitle("${text.getString(alert.time.label)} ${timeText(alert.minutes, settings.language)}")
        .setContentText(alert.city)
        .setContentIntent(open)
        .setTimeoutAfter((alert.until - now).coerceAtLeast(WINDOW_MS))
    shown = false
    closed = false
    // Yang sebelumnya dibuang, supaya yang baru tidak dianggap pembaruan diam-diam.
    notifications.cancel(POPUP)
    notifications.notify(POPUP, popup().build())
    // Popupnya sudah ditahan sistem sendiri dalam keadaan ini.
    if (shouldStayQuiet() || !isWorn()) return
    withTimeoutOrNull(WINDOW_MS) {
        launch {
            delay(SYSTEM_BUZZ_MS)
            if (!closed) buzzFour()
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || notifications.canUseFullScreenIntent()) {
            openFullScreen { popup().setFullScreenIntent(open, true).build() }
        }
    }
    notifications.cancel(FULL_SCREEN)
}

/** Siaran SCREEN_ON ditahan sistem selama receiver berjalan, jadi keadaan layar diperiksa langsung. */
private suspend fun Context.openFullScreen(notification: () -> Notification) {
    val power = getSystemService(PowerManager::class.java)
    while (!power.isInteractive) delay(SCREEN_CHECK_MS)
    delay(POPUP_MS)
    repeat(TRIES) {
        // Popup yang sudah hilang berarti diketuk atau ditutup pengguna.
        if (shown || notifications.activeNotifications.none { it.id == POPUP }) return
        notifications.cancel(FULL_SCREEN)
        notifications.notify(FULL_SCREEN, notification())
        delay(RETRY_MS)
    }
}

internal fun Context.onAlertShown() {
    shown = true
    notifications.cancel(FULL_SCREEN)
}

/** Tombol centang: getarannya berhenti dan notifikasinya hilang. */
internal fun Context.onAlertChecked() {
    closed = true
    notifications.cancel(POPUP)
    applicationContext.getSystemService(Vibrator::class.java).cancel()
}

/** Jangan Ganggu menyala, atau jam pasti tidak sedang dipakai: diisi daya, atau terkunci karena dilepas. */
private fun Context.shouldStayQuiet(): Boolean {
    val power = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    return notifications.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL ||
        (power?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0 ||
        getSystemService(KeyguardManager::class.java).isDeviceLocked
}

/**
 * Sensor lepas-jam dibaca sekali, hanya pada waktu sholat, lalu langsung dimatikan. Diizinkan Geri sebagai pengecualian.
 * Jika sensornya tidak ada atau tidak menjawab, jam dianggap dipakai supaya pengingatnya tidak hilang.
 */
private suspend fun Context.isWorn(): Boolean {
    val sensors = getSystemService(SensorManager::class.java)
    val sensor = sensors.getDefaultSensor(Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT) ?: return true
    return withTimeoutOrNull(WORN_TIMEOUT_MS) {
        suspendCancellableCoroutine { waiting ->
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    sensors.unregisterListener(this)
                    if (waiting.isActive) waiting.resume(event.values[0] != 0f)
                }

                override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
            }
            waiting.invokeOnCancellation { sensors.unregisterListener(listener) }
            val started = sensors.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_FASTEST, Handler(Looper.getMainLooper()))
            if (!started && waiting.isActive) waiting.resume(true)
        }
    } ?: true
}

/** Jam mengabaikan pola getar dari saluran notifikasi dan menolak jenis notifikasi dari latar belakang. */
private fun Context.buzzFour() {
    val vibrator = applicationContext.getSystemService(Vibrator::class.java)
    val effect = VibrationEffect.createWaveform(FOUR_BUZZES, -1)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(effect, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
    }
}

/** Pengingatnya berhenti sampai lokasi diperbarui, jadi pengguna diberi tahu. */
private fun Context.showZoneNotice(settings: Settings) {
    if (!notifications.areNotificationsEnabled()) return
    val text = localized(settings.language)
    val open = PendingIntent.getActivity(
        this, 1,
        Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(MainActivity.EXTRA_PRAYER, true),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    notifications.notify(
        ZONE,
        builder(text, settings)
            .setContentTitle(text.getString(R.string.prayer_moved))
            .setContentText(text.getString(R.string.prayer_moved_text))
            .setContentIntent(open)
            .build(),
    )
}

private fun Context.builder(text: Context, settings: Settings): Notification.Builder {
    notifications.createNotificationChannel(
        NotificationChannel(CHANNEL, text.getString(R.string.prayer_reminder), NotificationManager.IMPORTANCE_HIGH)
            .apply { enableVibration(true) },
    )
    return Notification.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.ic_dzal)
        .setColor(schemeOf(settings.accent).primary.toArgb())
        .setCategory(Notification.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setLocalOnly(true)
}
