package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.WaitDuration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.modoFuerteDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "modo_fuerte_settings"
)

data class StoredSettings(
    val autoAfterVibrateEnabled: Boolean = true,
    val waitDuration: WaitDuration = WaitDuration.TEST_10S,
    val dailyScheduleEnabled: Boolean = true,
    val scheduleHour: Int = 18,
    val scheduleMinute: Int = 0,
    val targetVolumePercent: Int = 90,
    val testSoundEnabled: Boolean = true,
    val fastCountdownEnabled: Boolean = false
)

class ModoFuertePreferences(private val context: Context) {

    private object Keys {
        val AUTO_ENABLED = booleanPreferencesKey("auto_enabled")
        val WAIT_DURATION = stringPreferencesKey("wait_duration")
        val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        val SCHEDULE_HOUR = intPreferencesKey("schedule_hour")
        val SCHEDULE_MINUTE = intPreferencesKey("schedule_minute")
        val TARGET_VOLUME = intPreferencesKey("target_volume")
        val TEST_SOUND_ENABLED = booleanPreferencesKey("test_sound_enabled")
        val FAST_COUNTDOWN_ENABLED = booleanPreferencesKey("fast_countdown_enabled")
    }

    val settingsFlow: Flow<StoredSettings> = context.modoFuerteDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            StoredSettings(
                autoAfterVibrateEnabled = prefs[Keys.AUTO_ENABLED] ?: true,
                waitDuration = WaitDuration.fromKey(prefs[Keys.WAIT_DURATION]),
                dailyScheduleEnabled = prefs[Keys.SCHEDULE_ENABLED] ?: true,
                scheduleHour = (prefs[Keys.SCHEDULE_HOUR] ?: 18).coerceIn(0, 23),
                scheduleMinute = (prefs[Keys.SCHEDULE_MINUTE] ?: 0).coerceIn(0, 59),
                targetVolumePercent = (prefs[Keys.TARGET_VOLUME] ?: 90).coerceIn(30, 100),
                testSoundEnabled = prefs[Keys.TEST_SOUND_ENABLED] ?: true,
                fastCountdownEnabled = prefs[Keys.FAST_COUNTDOWN_ENABLED] ?: false
            )
        }

    suspend fun setAutoEnabled(enabled: Boolean) {
        context.modoFuerteDataStore.edit { it[Keys.AUTO_ENABLED] = enabled }
    }

    suspend fun setWaitDuration(duration: WaitDuration) {
        context.modoFuerteDataStore.edit { it[Keys.WAIT_DURATION] = duration.key }
    }

    suspend fun setDailyScheduleEnabled(enabled: Boolean) {
        context.modoFuerteDataStore.edit { it[Keys.SCHEDULE_ENABLED] = enabled }
    }

    suspend fun setScheduleTime(hour: Int, minute: Int) {
        context.modoFuerteDataStore.edit {
            it[Keys.SCHEDULE_HOUR] = hour.coerceIn(0, 23)
            it[Keys.SCHEDULE_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setTargetVolume(percent: Int) {
        context.modoFuerteDataStore.edit {
            it[Keys.TARGET_VOLUME] = percent.coerceIn(30, 100)
        }
    }

    suspend fun setTestSoundEnabled(enabled: Boolean) {
        context.modoFuerteDataStore.edit { it[Keys.TEST_SOUND_ENABLED] = enabled }
    }

    suspend fun setFastCountdownEnabled(enabled: Boolean) {
        context.modoFuerteDataStore.edit { it[Keys.FAST_COUNTDOWN_ENABLED] = enabled }
    }
}
