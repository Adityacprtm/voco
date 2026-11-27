package dev.adityacprtm.voco.domain.model

data class VocoSettings(
    val cityId: String = DEFAULT_CITY_ID,
    val cityName: String = DEFAULT_CITY_NAME,
    val latitude: Double = DEFAULT_LATITUDE,
    val longitude: Double = DEFAULT_LONGITUDE,
    val aladhanMethod: Int = DEFAULT_ALADHAN_METHOD, // 20 = Kemenag RI
    val savedCastRouteId: String? = null,
    val savedCastDeviceName: String? = null,
    val azanVolume: Float = 0.70f,
    val restoreOriginalVolume: Boolean = true,
    val enabledPrayers: Map<PrayerType, Boolean> = PrayerType.entries.associateWith { true },
    val prayerOffsetsMinutes: Map<PrayerType, Int> = PrayerType.entries.associateWith { 0 },
    val customRegularAudioUri: String? = null,
    val customFajrAudioUri: String? = null
) {
    fun isPrayerEnabled(prayer: PrayerType): Boolean = enabledPrayers[prayer] ?: true

    fun offsetFor(prayer: PrayerType): Int = (prayerOffsetsMinutes[prayer] ?: 0).coerceIn(-15, 15)

    companion object {
        const val DEFAULT_CITY_ID = "1301" // Kota Jakarta (MyQuran Kemenag RI)
        const val DEFAULT_CITY_NAME = "KOTA JAKARTA"
        const val DEFAULT_LATITUDE = -6.2088
        const val DEFAULT_LONGITUDE = 106.8456
        const val DEFAULT_ALADHAN_METHOD = 20
    }
}
