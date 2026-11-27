package dev.adityacprtm.voco.domain.usecase

import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class CalculateNextPrayerUseCaseTest {

    private val useCase = CalculateNextPrayerUseCase()
    private val zone = ZoneId.of("Asia/Jakarta")
    private val today = LocalDate.of(2026, 6, 1)
    private val tomorrow = today.plusDays(1)

    private fun scheduleFor(date: LocalDate) = DailyPrayerSchedule(
        date = date,
        cityId = "1301",
        cityName = "KOTA JAKARTA",
        subuh = LocalTime.of(4, 38),
        dzuhur = LocalTime.of(11, 55),
        ashar = LocalTime.of(15, 16),
        maghrib = LocalTime.of(17, 48),
        isya = LocalTime.of(19, 2),
        source = "MyQuran (Kemenag RI)"
    )

    @Test
    fun `returns next enabled prayer with offset applied`() {
        val now = ZonedDateTime.of(today, LocalTime.of(11, 50), zone)
        val settings = VocoSettings(
            prayerOffsetsMinutes = mapOf(PrayerType.DZUHUR to 3)
        )

        val next = useCase(scheduleFor(today), scheduleFor(tomorrow), settings, now, zone)

        assertNotNull(next)
        assertEquals(PrayerType.DZUHUR, next!!.prayerType)
        assertEquals(LocalTime.of(11, 58), next.scheduledDateTime.toLocalTime())
        assertEquals(Duration.ofMinutes(8), next.remaining)
    }

    @Test
    fun `skips disabled prayers and rolls over to tomorrow subuh after isya`() {
        val now = ZonedDateTime.of(today, LocalTime.of(19, 10), zone)
        val settings = VocoSettings(
            enabledPrayers = PrayerType.entries.associateWith { it != PrayerType.ISYA }
        )

        val next = useCase(scheduleFor(today), scheduleFor(tomorrow), settings, now, zone)

        assertNotNull(next)
        assertEquals(PrayerType.SUBUH, next!!.prayerType)
        assertEquals(tomorrow, next.scheduledDateTime.toLocalDate())
    }

    @Test
    fun `returns null when all prayers are disabled`() {
        val now = ZonedDateTime.of(today, LocalTime.of(8, 0), zone)
        val settings = VocoSettings(
            enabledPrayers = PrayerType.entries.associateWith { false }
        )

        val next = useCase(scheduleFor(today), scheduleFor(tomorrow), settings, now, zone)

        assertNull(next)
    }
}
