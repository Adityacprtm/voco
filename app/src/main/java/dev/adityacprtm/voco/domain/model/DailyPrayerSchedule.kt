package dev.adityacprtm.voco.domain.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class DailyPrayerSchedule(
    val date: LocalDate,
    val cityId: String,
    val cityName: String,
    val subuh: LocalTime,
    val dzuhur: LocalTime,
    val ashar: LocalTime,
    val maghrib: LocalTime,
    val isya: LocalTime,
    val source: String
) {
    fun timeFor(prayer: PrayerType): LocalTime = when (prayer) {
        PrayerType.SUBUH -> subuh
        PrayerType.DZUHUR -> dzuhur
        PrayerType.ASHAR -> ashar
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISYA -> isya
    }

    fun adjustedTimeFor(prayer: PrayerType, offsetMinutes: Int): LocalTime =
        timeFor(prayer).plusMinutes(offsetMinutes.toLong())

    companion object {
        val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
