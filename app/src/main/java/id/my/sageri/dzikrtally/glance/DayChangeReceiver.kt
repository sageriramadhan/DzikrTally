package id.my.sageri.dzikrtally.glance

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import id.my.sageri.dzikrtally.DzikrTallyApplication
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

/** Hari berganti, atau jam maupun zona waktunya diubah: widget dan kartu perlu isi baru. */
class DayChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        (context.applicationContext as DzikrTallyApplication).refreshGlances().invokeOnCompletion { pending.finish() }
    }
}

/** Awal hari [epochDay] di zona waktu jam. */
internal fun startOfDayMillis(epochDay: Long): Long =
    LocalDate.ofEpochDay(epochDay).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

/**
 * Dipasang ulang setiap kali isi diminta, jadi berhenti sendiri jika tidak ada widget atau kartu.
 * Memakai [AlarmManager.RTC] supaya jam yang sedang tidur tidak dibangunkan. Alarmnya menyusul saat
 * jam dipakai lagi.
 */
internal fun Context.scheduleDayChange(today: Long) {
    val intent = PendingIntent.getBroadcast(
        this,
        0,
        Intent(this, DayChangeReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    getSystemService(AlarmManager::class.java)
        .setWindow(AlarmManager.RTC, startOfDayMillis(today + 1), Duration.ofMinutes(10).toMillis(), intent)
}
