package id.my.sageri.dzikrtally.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import id.my.sageri.dzikrtally.domain.Settings
import kotlinx.coroutines.flow.first

class SettingsStore(private val dataStore: DataStore<Preferences>) {

    /** Nilai yang tidak dikenal kembali ke bawaan. */
    suspend fun load(default: Settings = Settings()): Settings {
        val prefs = dataStore.data.first()
        return Settings(
            language = prefs[LANGUAGE].toEnum(default.language),
            welcomed = prefs[WELCOMED] ?: default.welcomed,
            vibration = prefs[VIBRATION].toEnum(default.vibration),
            multiple = prefs[MULTIPLE]?.takeIf { it in Settings.MULTIPLE_RANGE } ?: default.multiple,
            changeCue = prefs[CHANGE_CUE] ?: default.changeCue,
            idleSeconds = prefs[IDLE]?.takeIf { it in Settings.IDLE_SECONDS } ?: default.idleSeconds,
            dimMs = prefs[DIM]?.takeIf { it in Settings.DIM_CHOICES_MS } ?: default.dimMs,
            dimLevel = prefs[DIM_LEVEL].toEnum(default.dimLevel),
            accent = prefs[ACCENT].toEnum(default.accent),
            arabicSize = prefs[ARABIC].toEnum(default.arabicSize),
            latinSize = prefs[LATIN].toEnum(default.latinSize),
            meaningSize = prefs[MEANING].toEnum(default.meaningSize),
            pinch = prefs[PINCH].toEnum(default.pinch),
            pinchSensitivity = prefs[PINCH_SENSITIVITY].toEnum(default.pinchSensitivity),
            pinchVibration = prefs[PINCH_VIBRATION].toEnum(default.pinchVibration),
            reminder = prefs[REMINDER] ?: default.reminder,
            reminderTimes = prefs[REMINDER_TIMES]?.split(",")?.map { it.toIntOrNull() ?: -1 }
                ?.takeIf { times -> times.all { it in Settings.MINUTES_OF_DAY } } ?: default.reminderTimes,
            reminderAsked = prefs[REMINDER_ASKED] ?: default.reminderAsked,
        )
    }

    suspend fun save(settings: Settings) {
        dataStore.edit { prefs ->
            prefs[LANGUAGE] = settings.language.name
            prefs[WELCOMED] = settings.welcomed
            prefs[VIBRATION] = settings.vibration.name
            prefs[MULTIPLE] = settings.multiple
            prefs[CHANGE_CUE] = settings.changeCue
            prefs[IDLE] = settings.idleSeconds
            prefs[DIM] = settings.dimMs
            prefs[DIM_LEVEL] = settings.dimLevel.name
            prefs[ACCENT] = settings.accent.name
            prefs[ARABIC] = settings.arabicSize.name
            prefs[LATIN] = settings.latinSize.name
            prefs[MEANING] = settings.meaningSize.name
            prefs[PINCH] = settings.pinch.name
            prefs[PINCH_SENSITIVITY] = settings.pinchSensitivity.name
            prefs[PINCH_VIBRATION] = settings.pinchVibration.name
            prefs[REMINDER] = settings.reminder
            prefs[REMINDER_TIMES] = settings.reminderTimes.joinToString(",")
            prefs[REMINDER_ASKED] = settings.reminderAsked
        }
    }

    private inline fun <reified E : Enum<E>> String?.toEnum(default: E): E =
        enumValues<E>().find { it.name == this } ?: default

    private companion object {
        val LANGUAGE = stringPreferencesKey("language")
        val WELCOMED = booleanPreferencesKey("welcomed")
        val VIBRATION = stringPreferencesKey("vibration")
        val MULTIPLE = intPreferencesKey("multiple")
        val CHANGE_CUE = booleanPreferencesKey("change_cue")
        val IDLE = intPreferencesKey("idle_seconds")
        val DIM = intPreferencesKey("dim_ms")
        val DIM_LEVEL = stringPreferencesKey("dim_level")
        val ACCENT = stringPreferencesKey("accent")
        val ARABIC = stringPreferencesKey("arabic_size")
        val LATIN = stringPreferencesKey("latin_size")
        val MEANING = stringPreferencesKey("meaning_size")
        val PINCH = stringPreferencesKey("pinch")
        val PINCH_SENSITIVITY = stringPreferencesKey("pinch_sensitivity")
        val PINCH_VIBRATION = stringPreferencesKey("pinch_vibration")
        val REMINDER = booleanPreferencesKey("reminder")

        /** Contoh: "750,1110". */
        val REMINDER_TIMES = stringPreferencesKey("reminder_times")
        val REMINDER_ASKED = booleanPreferencesKey("reminder_asked")
    }
}
