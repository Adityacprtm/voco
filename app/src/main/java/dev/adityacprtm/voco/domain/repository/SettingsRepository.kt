package dev.adityacprtm.voco.domain.repository

import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<VocoSettings>
    suspend fun getCurrentSettings(): VocoSettings
    suspend fun updateCity(cityId: String, cityName: String)
    suspend fun updateCoordinates(latitude: Double, longitude: Double)
    suspend fun updateSavedCastDevice(routeId: String?, deviceName: String?)
    suspend fun updateAzanVolume(volume: Float)
    suspend fun updateRestoreOriginalVolume(restore: Boolean)
    suspend fun updatePrayerEnabled(prayer: PrayerType, enabled: Boolean)
    suspend fun updatePrayerOffset(prayer: PrayerType, offsetMinutes: Int)
    suspend fun updateCustomRegularAudioUri(uri: String?)
    suspend fun updateCustomFajrAudioUri(uri: String?)
}
