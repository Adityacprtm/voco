package dev.adityacprtm.voco.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "prayer_schedules")
data class PrayerScheduleEntity(
    @PrimaryKey val isoDate: String, // YYYY-MM-DD
    val cityId: String,
    val cityName: String,
    val subuh: String,               // HH:mm
    val dzuhur: String,              // HH:mm
    val ashar: String,               // HH:mm
    val maghrib: String,             // HH:mm
    val isya: String,                // HH:mm
    val source: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): DailyPrayerSchedule = DailyPrayerSchedule(
        date = LocalDate.parse(isoDate),
        cityId = cityId,
        cityName = cityName,
        subuh = LocalTime.parse(subuh),
        dzuhur = LocalTime.parse(dzuhur),
        ashar = LocalTime.parse(ashar),
        maghrib = LocalTime.parse(maghrib),
        isya = LocalTime.parse(isya),
        source = source
    )
}
