package dev.adityacprtm.voco.domain.usecase

import dev.adityacprtm.voco.domain.repository.PrayerRepository
import dev.adityacprtm.voco.domain.repository.SettingsRepository
import dev.adityacprtm.voco.scheduler.PrayerAlarmScheduler
import java.time.LocalDate
import javax.inject.Inject

class SyncAndSchedulePrayersUseCase @Inject constructor(
    private val prayerRepository: PrayerRepository,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: PrayerAlarmScheduler
) {
    suspend operator fun invoke(forceRemoteSync: Boolean = false): Result<Unit> {
        val settings = settingsRepository.getCurrentSettings()
        val today = LocalDate.now()
        val cachedUpcoming = prayerRepository.getSchedulesFrom(today, limit = 10)

        var syncResult: Result<Int> = Result.success(cachedUpcoming.size)
        if (forceRemoteSync || cachedUpcoming.size < 7) {
            syncResult = prayerRepository.syncMonthlySchedule(
                cityId = settings.cityId,
                cityName = settings.cityName,
                latitude = settings.latitude,
                longitude = settings.longitude,
                aladhanMethod = settings.aladhanMethod,
                referenceDate = today
            )
        }

        // Always schedule from whatever is available in Room (offline-first guarantee)
        val todaySchedule = prayerRepository.getSchedule(today)
        val tomorrowSchedule = prayerRepository.getSchedule(today.plusDays(1))
        alarmScheduler.scheduleUpcomingPrayers(
            todaySchedule = todaySchedule,
            tomorrowSchedule = tomorrowSchedule,
            settings = settings
        )

        return if (todaySchedule != null) {
            Result.success(Unit)
        } else {
            syncResult.map { Unit }
        }
    }
}
