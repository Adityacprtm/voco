package dev.adityacprtm.voco.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Schedules exact-second prayer alarms using AlarmManager.setExactAndAllowWhileIdle()
 * so Azan triggers reliably even when the device is in Android Doze mode.
 */
@Singleton
class PrayerAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleUpcomingPrayers(
        todaySchedule: DailyPrayerSchedule?,
        tomorrowSchedule: DailyPrayerSchedule?,
        settings: VocoSettings,
        now: ZonedDateTime = ZonedDateTime.now()
    ) {
        val zone = now.zone

        for (prayer in PrayerType.entries) {
            if (!settings.isPrayerEnabled(prayer)) {
                cancelAlarm(prayer)
                continue
            }

            val nextTrigger = findNextTriggerForPrayer(
                prayer = prayer,
                todaySchedule = todaySchedule,
                tomorrowSchedule = tomorrowSchedule,
                offsetMinutes = settings.offsetFor(prayer),
                now = now,
                zone = zone
            )

            if (nextTrigger != null) {
                scheduleExactAlarm(prayer, nextTrigger)
            } else {
                cancelAlarm(prayer)
            }
        }
    }

    fun cancelAlarm(prayer: PrayerType) {
        val pendingIntent = buildPendingIntent(prayer)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun findNextTriggerForPrayer(
        prayer: PrayerType,
        todaySchedule: DailyPrayerSchedule?,
        tomorrowSchedule: DailyPrayerSchedule?,
        offsetMinutes: Int,
        now: ZonedDateTime,
        zone: ZoneId
    ): ZonedDateTime? {
        if (todaySchedule != null) {
            val todayTime = ZonedDateTime.of(
                todaySchedule.date,
                todaySchedule.adjustedTimeFor(prayer, offsetMinutes),
                zone
            )
            if (todayTime.isAfter(now)) return todayTime
        }
        if (tomorrowSchedule != null) {
            val tomorrowTime = ZonedDateTime.of(
                tomorrowSchedule.date,
                tomorrowSchedule.adjustedTimeFor(prayer, offsetMinutes),
                zone
            )
            if (tomorrowTime.isAfter(now)) return tomorrowTime
        }
        return null
    }

    private fun scheduleExactAlarm(prayer: PrayerType, triggerAt: ZonedDateTime) {
        val triggerMillis = triggerAt.toInstant().toEpochMilli()
        val pendingIntent = buildPendingIntent(prayer)

        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
            Log.i(TAG, "Scheduled exact alarm for ${prayer.displayName} at $triggerAt")
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
            Log.w(TAG, "Exact alarm permission missing; scheduled inexact fallback for ${prayer.displayName}")
        }
    }

    private fun buildPendingIntent(prayer: PrayerType): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_TRIGGER_AZAN
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TYPE, prayer.name)
        }
        return PendingIntent.getBroadcast(
            context,
            prayer.alarmRequestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "PrayerAlarmScheduler"
    }
}
