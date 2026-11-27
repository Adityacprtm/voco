package dev.adityacprtm.voco.domain.repository

import dev.adityacprtm.voco.domain.model.CityOption
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface PrayerRepository {
    fun observeSchedule(date: LocalDate): Flow<DailyPrayerSchedule?>
    suspend fun getSchedule(date: LocalDate): DailyPrayerSchedule?
    suspend fun getSchedulesFrom(startDate: LocalDate, limit: Int = 30): List<DailyPrayerSchedule>
    suspend fun syncMonthlySchedule(
        cityId: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
        aladhanMethod: Int,
        referenceDate: LocalDate = LocalDate.now()
    ): Result<Int>
    suspend fun searchIndonesianCities(query: String): Result<List<CityOption>>
}
