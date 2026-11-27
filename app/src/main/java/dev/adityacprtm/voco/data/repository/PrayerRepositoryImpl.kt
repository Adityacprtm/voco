package dev.adityacprtm.voco.data.repository

import dev.adityacprtm.voco.data.local.PrayerScheduleDao
import dev.adityacprtm.voco.data.local.PrayerScheduleEntity
import dev.adityacprtm.voco.data.remote.AladhanApiService
import dev.adityacprtm.voco.data.remote.MyQuranApiService
import dev.adityacprtm.voco.domain.model.CityOption
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrayerRepositoryImpl @Inject constructor(
    private val myQuranApi: MyQuranApiService,
    private val aladhanApi: AladhanApiService,
    private val dao: PrayerScheduleDao
) : PrayerRepository {

    override fun observeSchedule(date: LocalDate): Flow<DailyPrayerSchedule?> =
        dao.observeByDate(date.toString()).map { it?.toDomain() }

    override suspend fun getSchedule(date: LocalDate): DailyPrayerSchedule? =
        dao.getByDate(date.toString())?.toDomain()

    override suspend fun getSchedulesFrom(startDate: LocalDate, limit: Int): List<DailyPrayerSchedule> =
        dao.getFromDate(startDate.toString(), limit).map { it.toDomain() }

    /**
     * Fetches the current month and next month (guaranteeing >= 30 days cached offline).
     * Tries MyQuran API v2 (Kemenag RI) first when a cityId is set, then falls back to Aladhan API.
     */
    override suspend fun syncMonthlySchedule(
        cityId: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
        aladhanMethod: Int,
        referenceDate: LocalDate
    ): Result<Int> = runCatching {
        val monthsToFetch = listOf(
            YearMonth.from(referenceDate),
            YearMonth.from(referenceDate).plusMonths(1)
        )

        val entities = mutableListOf<PrayerScheduleEntity>()
        for (ym in monthsToFetch) {
            val fetched = runCatching {
                fetchFromMyQuran(cityId, ym)
            }.getOrElse {
                fetchFromAladhan(cityId, cityName, latitude, longitude, aladhanMethod, ym)
            }
            entities += fetched
        }

        if (entities.isEmpty()) {
            error("No prayer schedules returned from remote APIs")
        }

        dao.upsertAll(entities)
        dao.pruneOlderThan(referenceDate.minusDays(2).toString())
        entities.size
    }

    override suspend fun searchIndonesianCities(query: String): Result<List<CityOption>> = runCatching {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@runCatching emptyList()
        val response = myQuranApi.searchCities(trimmed)
        if (!response.status) return@runCatching emptyList()
        response.data.map { CityOption(id = it.id.content, name = it.lokasi) }
    }

    private suspend fun fetchFromMyQuran(
        cityId: String,
        yearMonth: YearMonth
    ): List<PrayerScheduleEntity> {
        val monthStr = yearMonth.monthValue.toString().padStart(2, '0')
        val response = myQuranApi.getMonthlySchedule(
            cityId = cityId,
            year = yearMonth.year,
            month = monthStr
        )
        val payload = response.data ?: error("Empty MyQuran response for $cityId/$yearMonth")
        if (!response.status || payload.jadwal.isEmpty()) {
            error("MyQuran returned empty jadwal")
        }
        return payload.jadwal.map { day ->
            PrayerScheduleEntity(
                isoDate = day.isoDate,
                cityId = payload.id.content,
                cityName = payload.lokasi,
                subuh = normalizeHhMm(day.subuh),
                dzuhur = normalizeHhMm(day.dzuhur),
                ashar = normalizeHhMm(day.ashar),
                maghrib = normalizeHhMm(day.maghrib),
                isya = normalizeHhMm(day.isya),
                source = "MyQuran (Kemenag RI)"
            )
        }
    }

    private suspend fun fetchFromAladhan(
        cityId: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
        method: Int,
        yearMonth: YearMonth
    ): List<PrayerScheduleEntity> {
        val response = aladhanApi.getMonthlyCalendar(
            year = yearMonth.year,
            month = yearMonth.monthValue,
            latitude = latitude,
            longitude = longitude,
            method = method
        )
        if (response.code != 200 || response.data.isEmpty()) {
            error("Aladhan API failed with code ${response.code}")
        }
        return response.data.map { day ->
            val parsedDate = LocalDate.parse(day.date.gregorian.date, ALADHAN_DATE_FORMAT)
            PrayerScheduleEntity(
                isoDate = parsedDate.toString(),
                cityId = cityId,
                cityName = cityName,
                subuh = normalizeHhMm(day.timings.fajr),
                dzuhur = normalizeHhMm(day.timings.dhuhr),
                ashar = normalizeHhMm(day.timings.asr),
                maghrib = normalizeHhMm(day.timings.maghrib),
                isya = normalizeHhMm(day.timings.isha),
                source = "Aladhan API"
            )
        }
    }

    companion object {
        private val ALADHAN_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        private val HHMM_REGEX = Regex("""(\d{1,2}:\d{2})""")

        internal fun normalizeHhMm(raw: String): String {
            val match = HHMM_REGEX.find(raw)?.value ?: raw.trim()
            val parts = match.split(":")
            return "${parts[0].padStart(2, '0')}:${parts[1].padStart(2, '0')}"
        }
    }
}
