package dev.adityacprtm.voco.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PrayerScheduleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VocoDatabase : RoomDatabase() {
    abstract fun prayerScheduleDao(): PrayerScheduleDao

    companion object {
        const val DATABASE_NAME = "voco_prayers.db"
    }
}
