package id.my.sageri.dzikrtally

import android.app.Application
import android.os.SystemClock
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import id.my.sageri.dzikrtally.data.CounterStore
import id.my.sageri.dzikrtally.data.Haptics
import id.my.sageri.dzikrtally.data.LocationSource
import id.my.sageri.dzikrtally.data.PinchSensor
import id.my.sageri.dzikrtally.data.SettingsStore
import id.my.sageri.dzikrtally.data.SystemPinch
import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DzikirAlarm
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.PrayerAlert
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.glance.updateGlances
import id.my.sageri.dzikrtally.reminder.alertPrayer
import id.my.sageri.dzikrtally.reminder.remind
import id.my.sageri.dzikrtally.reminder.scheduleReminders
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Application.counterDataStore by preferencesDataStore(
    name = "counter",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

private val Application.settingsDataStore by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Sesi hidup selama proses aplikasi, jadi penulisan tidak terputus saat layar ditutup. */
class DzikrTallyApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _flow = MutableStateFlow<SessionFlow?>(null)

    /** Null selama data masih dibaca. */
    val flow: StateFlow<SessionFlow?> = _flow

    private val _settings = MutableStateFlow(Settings())

    /** Sudah berisi data tersimpan begitu [flow] tidak null. */
    val settings: StateFlow<Settings> = _settings

    private val pendingSettings = Channel<Settings>(Channel.CONFLATED)
    val pinchSensor by lazy { PinchSensor(this) }
    val systemPinch by lazy { SystemPinch(this) }
    val locations by lazy { LocationSource(this) }
    private val haptics by lazy { Haptics(this, onPlay = pinchSensor::disturb) { settings.value.vibrationOf(it) } }

    fun changeSettings(new: Settings) {
        val old = _settings.value
        _settings.value = new
        pendingSettings.trySend(new)
        // Contoh getaran, supaya tingkatnya bisa langsung dirasakan.
        if (new.vibration != old.vibration) haptics.play(Buzz.MULTIPLE)
        if (new.pinchVibration != old.pinchVibration) haptics.play(Buzz.PINCH)
        if (new.reminderPart() != old.reminderPart()) scope.launch { scheduleReminders() }
    }

    /** Layar aplikasi sedang tampil. */
    @Volatile
    var appVisible = false

    /** Yang menentukan alarm pengingat. */
    private fun Settings.reminderPart() =
        listOf(reminder, reminderTimes, dzikirTimes, dzikirDelay, prayerAlert, prayerAlertTimes, location, city)

    /** [alarm] null jika hanya perlu memasang ulang alarmnya, termasuk alarm waktu sholat. */
    fun onReminder(alarm: DzikirAlarm?, zoneChanged: Boolean = false): Job = scope.launch {
        flow.filterNotNull().first()
        scheduleReminders(zoneChanged)
        if (alarm != null) remind(alarm)
    }

    /** Alarm berikutnya dipasang bersamaan, supaya tidak menunggu pengingatnya selesai. */
    fun onPrayerAlarm(alert: PrayerAlert): Job = scope.launch {
        flow.filterNotNull().first()
        launch { scheduleReminders() }
        alertPrayer(alert)
    }

    /** Kartu dan widget mengambil angka terbaru setelah penghitung ditutup dan saat hari berganti. */
    fun refreshGlances(): Job = scope.launch { updateGlances(this@DzikrTallyApplication) }

    override fun onCreate() {
        super.onCreate()
        val store = CounterStore(counterDataStore)
        val settingsStore = SettingsStore(settingsDataStore)
        // Satu penulis berurutan. Jika ketukan lebih cepat dari penulisan, yang terbaru menang.
        val pending = Channel<CounterState>(Channel.CONFLATED)
        scope.launch {
            val catalog = assets.open("dzikir.json").bufferedReader().use { it.readText() }
                .let(DzikirCatalog::parse)
            _settings.value = settingsStore.load(Settings(language = Language.of(Locale.getDefault().language)))
            val session = DzikirSession(
                catalog = catalog,
                initial = store.load(),
                settings = settings::value,
                today = { LocalDate.now().toEpochDay() },
                now = System::currentTimeMillis,
                save = { pending.trySend(it) },
                buzz = haptics::play,
            )
            _flow.value = SessionFlow(session, now = SystemClock::elapsedRealtime, buzz = haptics::play)
            launch { for (new in pendingSettings) settingsStore.save(new) }
            for (state in pending) store.save(state)
        }
    }
}
