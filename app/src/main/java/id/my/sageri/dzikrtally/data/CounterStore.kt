package id.my.sageri.dzikrtally.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import id.my.sageri.dzikrtally.domain.CounterState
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
        )
    }

    suspend fun save(state: CounterState) {
        dataStore.edit { prefs ->
            prefs[ACTIVE_ID] = state.activeId
            prefs[COUNT] = state.count
            prefs[TARGET_REACHED] = state.targetReached
            state.customTargets.forEach { (id, target) ->
                prefs[intPreferencesKey(TARGET_PREFIX + id)] = target
            }
        }
    }

    private companion object {
        const val TARGET_PREFIX = "target_"
        val ACTIVE_ID = stringPreferencesKey("active_id")
        val COUNT = intPreferencesKey("count")
        val TARGET_REACHED = booleanPreferencesKey("reached")
    }
}
