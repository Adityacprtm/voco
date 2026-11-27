package dev.adityacprtm.voco.domain.usecase

import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.model.NextPrayerInfo
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject

class CalculateNextPrayerUseCase @Inject constructor() {

    operator fun invoke(
        todaySchedule: DailyPrayerSchedule?,
        tomorrowSchedule: DailyPrayerSchedule?,
        settings: VocoSettings,
        now: ZonedDateTime = ZonedDateTime.now(),
        zoneId: ZoneId = now.zone
    ): NextPrayerInfo? {
        val candidates = buildList {
            if (todaySchedule != null) {
                addAll(buildDayCandidates(todaySchedule, settings, zoneId))
            }
            if (tomorrowSchedule != null) {
                addAll(buildDayCandidates(tomorrowSchedule, settings, zoneId))
            }
        }

        val next = candidates
            .filter { it.second.isAfter(now) }
            .minByOrNull { it.second }
            ?: return null

        return NextPrayerInfo(
            prayerType = next.first,
            scheduledDateTime = next.second,
            remaining = Duration.between(now, next.second).coerceAtLeast(Duration.ZERO)
        )
    }

    private fun buildDayCandidates(
        schedule: DailyPrayerSchedule,
        settings: VocoSettings,
        zoneId: ZoneId
    ): List<Pair<PrayerType, ZonedDateTime>> =
        PrayerType.entries
            .filter { settings.isPrayerEnabled(it) }
            .map { prayer ->
                val adjustedTime = schedule.adjustedTimeFor(prayer, settings.offsetFor(prayer))
                prayer to ZonedDateTime.of(schedule.date, adjustedTime, zoneId)
            }
}
