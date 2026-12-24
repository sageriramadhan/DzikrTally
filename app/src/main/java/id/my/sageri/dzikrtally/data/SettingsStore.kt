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
    suspend fun load(): Settings {
        val prefs = dataStore.data.first()
        val default = Settings()
        return Settings(
            vibration = prefs[VIBRATION].toEnum(default.vibration),
            multiple = prefs[MULTIPLE]?.takeIf { it in Settings.MULTIPLE_RANGE } ?: default.multiple,
            changeCue = prefs[CHANGE_CUE] ?: default.changeCue,
            idleSeconds = prefs[IDLE]?.takeIf { it in Settings.IDLE_SECONDS } ?: default.idleSeconds,
            dimShortMs = prefs[DIM_SHORT]?.takeIf { it in Settings.DIM_MS } ?: default.dimShortMs,
            dimLongMs = prefs[DIM_LONG]?.takeIf { it in Settings.DIM_MS } ?: default.dimLongMs,
            accent = prefs[ACCENT].toEnum(default.accent),
            arabicSize = prefs[ARABIC].toEnum(default.arabicSize),
            latinSize = prefs[LATIN].toEnum(default.latinSize),
            meaningSize = prefs[MEANING].toEnum(default.meaningSize),
        )
    }

    suspend fun save(settings: Settings) {
        dataStore.edit { prefs ->
            prefs[VIBRATION] = settings.vibration.name
            prefs[MULTIPLE] = settings.multiple
            prefs[CHANGE_CUE] = settings.changeCue
            prefs[IDLE] = settings.idleSeconds
            prefs[DIM_SHORT] = settings.dimShortMs
            prefs[DIM_LONG] = settings.dimLongMs
            prefs[ACCENT] = settings.accent.name
            prefs[ARABIC] = settings.arabicSize.name
            prefs[LATIN] = settings.latinSize.name
            prefs[MEANING] = settings.meaningSize.name
        }
    }

    private inline fun <reified E : Enum<E>> String?.toEnum(default: E): E =
        enumValues<E>().find { it.name == this } ?: default

    private companion object {
        val VIBRATION = stringPreferencesKey("vibration")
        val MULTIPLE = intPreferencesKey("multiple")
        val CHANGE_CUE = booleanPreferencesKey("change_cue")
        val IDLE = intPreferencesKey("idle_seconds")
        val DIM_SHORT = intPreferencesKey("dim_short_ms")
        val DIM_LONG = intPreferencesKey("dim_long_ms")
        val ACCENT = stringPreferencesKey("accent")
        val ARABIC = stringPreferencesKey("arabic_size")
        val LATIN = stringPreferencesKey("latin_size")
        val MEANING = stringPreferencesKey("meaning_size")
    }
}
