package dev.adityacprtm.voco.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerScheduleDao {

    @Query("SELECT * FROM prayer_schedules WHERE isoDate = :isoDate LIMIT 1")
    fun observeByDate(isoDate: String): Flow<PrayerScheduleEntity?>

    @Query("SELECT * FROM prayer_schedules WHERE isoDate = :isoDate LIMIT 1")
    suspend fun getByDate(isoDate: String): PrayerScheduleEntity?

    @Query(
        "SELECT * FROM prayer_schedules WHERE isoDate >= :startIsoDate " +
            "ORDER BY isoDate ASC LIMIT :limit"
    )
    suspend fun getFromDate(startIsoDate: String, limit: Int): List<PrayerScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(schedules: List<PrayerScheduleEntity>)

    @Query("DELETE FROM prayer_schedules WHERE isoDate < :cutoffIsoDate")
    suspend fun pruneOlderThan(cutoffIsoDate: String)
}
