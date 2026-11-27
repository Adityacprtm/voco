package dev.adityacprtm.voco.domain.model

enum class PrayerType(
    val displayName: String,
    val englishName: String,
    val alarmRequestCode: Int,
    val isFajr: Boolean = false
) {
    SUBUH(displayName = "Subuh", englishName = "Fajr", alarmRequestCode = 1001, isFajr = true),
    DZUHUR(displayName = "Dzuhur", englishName = "Dhuhr", alarmRequestCode = 1002),
    ASHAR(displayName = "Ashar", englishName = "Asr", alarmRequestCode = 1003),
    MAGHRIB(displayName = "Maghrib", englishName = "Maghrib", alarmRequestCode = 1004),
    ISYA(displayName = "Isya", englishName = "Isha", alarmRequestCode = 1005);

    companion object {
        fun fromNameOrNull(name: String?): PrayerType? =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
