package dev.adityacprtm.voco.data.repository

import dev.adityacprtm.voco.data.local.VocoPreferencesDataStore
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import dev.adityacprtm.voco.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: VocoPreferencesDataStore
) : SettingsRepository {

    override val settings: Flow<VocoSettings> = dataStore.settingsFlow

    override suspend fun getCurrentSettings(): VocoSettings = dataStore.settingsFlow.first()

    override suspend fun updateCity(cityId: String, cityName: String) =
        dataStore.updateCity(cityId, cityName)

    override suspend fun updateCoordinates(latitude: Double, longitude: Double) =
        dataStore.updateCoordinates(latitude, longitude)

    override suspend fun updateSavedCastDevice(routeId: String?, deviceName: String?) =
        dataStore.updateSavedCastDevice(routeId, deviceName)

    override suspend fun updateAzanVolume(volume: Float) =
        dataStore.updateAzanVolume(volume)

    override suspend fun updateRestoreOriginalVolume(restore: Boolean) =
        dataStore.updateRestoreOriginalVolume(restore)

    override suspend fun updatePrayerEnabled(prayer: PrayerType, enabled: Boolean) =
        dataStore.updatePrayerEnabled(prayer, enabled)

    override suspend fun updatePrayerOffset(prayer: PrayerType, offsetMinutes: Int) =
        dataStore.updatePrayerOffset(prayer, offsetMinutes)

    override suspend fun updateCustomRegularAudioUri(uri: String?) =
        dataStore.updateCustomRegularAudioUri(uri)

    override suspend fun updateCustomFajrAudioUri(uri: String?) =
        dataStore.updateCustomFajrAudioUri(uri)
}
