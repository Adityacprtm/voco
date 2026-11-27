package dev.adityacprtm.voco.domain.model

import java.time.Duration
import java.time.ZonedDateTime

data class NextPrayerInfo(
    val prayerType: PrayerType,
    val scheduledDateTime: ZonedDateTime,
    val remaining: Duration
)

data class CastDevice(
    val routeId: String,
    val name: String,
    val description: String = "",
    val isConnected: Boolean = false
)

data class CityOption(
    val id: String,
    val name: String
)

data class DeviceHealthStatus(
    val canScheduleExactAlarms: Boolean,
    val hasNotificationPermission: Boolean,
    val isIgnoringBatteryOptimizations: Boolean,
    val isWifiConnected: Boolean,
    val localIpAddress: String?
) {
    val allHealthy: Boolean
        get() = canScheduleExactAlarms &&
            hasNotificationPermission &&
            isIgnoringBatteryOptimizations &&
            isWifiConnected &&
            !localIpAddress.isNullOrBlank()
}
