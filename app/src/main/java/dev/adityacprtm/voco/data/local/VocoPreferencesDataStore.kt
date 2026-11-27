package dev.adityacprtm.voco.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.vocoDataStore: DataStore<Preferences> by preferencesDataStore(name = "voco_settings")

@Singleton
class VocoPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val ALADHAN_METHOD = intPreferencesKey("aladhan_method")
        val CAST_ROUTE_ID = stringPreferencesKey("cast_route_id")
        val CAST_DEVICE_NAME = stringPreferencesKey("cast_device_name")
        val AZAN_VOLUME = floatPreferencesKey("azan_volume")
        val RESTORE_VOLUME = booleanPreferencesKey("restore_volume")
        val CUSTOM_REGULAR_AUDIO_URI = stringPreferencesKey("custom_regular_audio_uri")
        val CUSTOM_FAJR_AUDIO_URI = stringPreferencesKey("custom_fajr_audio_uri")

        fun prayerEnabled(prayer: PrayerType) = booleanPreferencesKey("enabled_${prayer.name.lowercase()}")
        fun prayerOffset(prayer: PrayerType) = intPreferencesKey("offset_${prayer.name.lowercase()}")
    }

    val settingsFlow: Flow<VocoSettings> = context.vocoDataStore.data.map { prefs ->
        VocoSettings(
            cityId = prefs[Keys.CITY_ID] ?: VocoSettings.DEFAULT_CITY_ID,
            cityName = prefs[Keys.CITY_NAME] ?: VocoSettings.DEFAULT_CITY_NAME,
            latitude = prefs[Keys.LATITUDE] ?: VocoSettings.DEFAULT_LATITUDE,
            longitude = prefs[Keys.LONGITUDE] ?: VocoSettings.DEFAULT_LONGITUDE,
            aladhanMethod = prefs[Keys.ALADHAN_METHOD] ?: VocoSettings.DEFAULT_ALADHAN_METHOD,
            savedCastRouteId = prefs[Keys.CAST_ROUTE_ID],
            savedCastDeviceName = prefs[Keys.CAST_DEVICE_NAME],
            azanVolume = (prefs[Keys.AZAN_VOLUME] ?: 0.70f).coerceIn(0.05f, 1.0f),
            restoreOriginalVolume = prefs[Keys.RESTORE_VOLUME] ?: true,
            enabledPrayers = PrayerType.entries.associateWith { prayer ->
                prefs[Keys.prayerEnabled(prayer)] ?: true
            },
            prayerOffsetsMinutes = PrayerType.entries.associateWith { prayer ->
                (prefs[Keys.prayerOffset(prayer)] ?: 0).coerceIn(-15, 15)
            },
            customRegularAudioUri = prefs[Keys.CUSTOM_REGULAR_AUDIO_URI],
            customFajrAudioUri = prefs[Keys.CUSTOM_FAJR_AUDIO_URI]
        )
    }

    suspend fun updateCity(cityId: String, cityName: String) {
        context.vocoDataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.CITY_NAME] = cityName
        }
    }

    suspend fun updateCoordinates(latitude: Double, longitude: Double) {
        context.vocoDataStore.edit {
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
        }
    }

    suspend fun updateSavedCastDevice(routeId: String?, deviceName: String?) {
        context.vocoDataStore.edit {
            if (routeId.isNullOrBlank()) {
                it.remove(Keys.CAST_ROUTE_ID)
                it.remove(Keys.CAST_DEVICE_NAME)
            } else {
                it[Keys.CAST_ROUTE_ID] = routeId
                it[Keys.CAST_DEVICE_NAME] = deviceName ?: "Google Cast Speaker"
            }
        }
    }

    suspend fun updateAzanVolume(volume: Float) {
        context.vocoDataStore.edit {
            it[Keys.AZAN_VOLUME] = volume.coerceIn(0.05f, 1.0f)
        }
    }

    suspend fun updateRestoreOriginalVolume(restore: Boolean) {
        context.vocoDataStore.edit {
            it[Keys.RESTORE_VOLUME] = restore
        }
    }

    suspend fun updatePrayerEnabled(prayer: PrayerType, enabled: Boolean) {
        context.vocoDataStore.edit {
            it[Keys.prayerEnabled(prayer)] = enabled
        }
    }

    suspend fun updatePrayerOffset(prayer: PrayerType, offsetMinutes: Int) {
        context.vocoDataStore.edit {
            it[Keys.prayerOffset(prayer)] = offsetMinutes.coerceIn(-15, 15)
        }
    }

    suspend fun updateCustomRegularAudioUri(uri: String?) {
        context.vocoDataStore.edit {
            if (uri.isNullOrBlank()) it.remove(Keys.CUSTOM_REGULAR_AUDIO_URI)
            else it[Keys.CUSTOM_REGULAR_AUDIO_URI] = uri
        }
    }

    suspend fun updateCustomFajrAudioUri(uri: String?) {
        context.vocoDataStore.edit {
            if (uri.isNullOrBlank()) it.remove(Keys.CUSTOM_FAJR_AUDIO_URI)
            else it[Keys.CUSTOM_FAJR_AUDIO_URI] = uri
        }
    }
}
