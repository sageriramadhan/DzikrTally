package id.my.sageri.dzikrtally.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.History
import id.my.sageri.dzikrtally.domain.TARGET_RANGE
import kotlinx.coroutines.flow.first

class CounterStore(private val dataStore: DataStore<Preferences>) {

    suspend fun load(): CounterState {
        val prefs = dataStore.data.first()
        val default = CounterState()
        return CounterState(
            activeId = prefs[ACTIVE_ID] ?: default.activeId,
            count = (prefs[COUNT] ?: 0).coerceAtLeast(0),
            targetReached = prefs[TARGET_REACHED] ?: false,
            customTargets = prefs.asMap().entries
                .filter { it.key.name.startsWith(TARGET_PREFIX) }
                .associate { (key, value) ->
                    key.name.removePrefix(TARGET_PREFIX) to (value as Int).coerceIn(TARGET_RANGE)
                },
            history = History(
                prefs.asMap().entries
                    .filter { it.key.name.startsWith(HISTORY_PREFIX) }
                    .associate { (key, value) ->
                        key.name.removePrefix(HISTORY_PREFIX).toLong() to decodeDay(value as String)
                    },
            ),
            lastCountAt = prefs[LAST_COUNT_AT] ?: 0,
        )
    }

    suspend fun save(state: CounterState) {
        dataStore.edit { prefs ->
            prefs[ACTIVE_ID] = state.activeId
            prefs[COUNT] = state.count
            prefs[TARGET_REACHED] = state.targetReached
            prefs[LAST_COUNT_AT] = state.lastCountAt
            state.customTargets.forEach { (id, target) ->
                prefs[intPreferencesKey(TARGET_PREFIX + id)] = target
            }
            prefs.asMap().keys
                .filter { it.name.startsWith(HISTORY_PREFIX) && it.name.removePrefix(HISTORY_PREFIX).toLong() !in state.history.days }
                .forEach { prefs.remove(it) }
            state.history.days.forEach { (day, counts) ->
                prefs[stringPreferencesKey(HISTORY_PREFIX + day)] = encodeDay(counts)
            }
        }
    }

    private companion object {
        const val TARGET_PREFIX = "target_"
        const val HISTORY_PREFIX = "history_"
        val ACTIVE_ID = stringPreferencesKey("active_id")
        val COUNT = intPreferencesKey("count")
        val TARGET_REACHED = booleanPreferencesKey("reached")
        val LAST_COUNT_AT = longPreferencesKey("last_count_at")

        /** Contoh: "tasbih=33,tahmid=20". */
        fun encodeDay(counts: Map<String, Int>) = counts.entries.joinToString(",") { "${it.key}=${it.value}" }

        fun decodeDay(text: String) = text.split(",").associate {
            it.substringBefore("=") to it.substringAfter("=").toInt()
        }
    }
}
