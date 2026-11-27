package dev.adityacprtm.voco.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.adityacprtm.voco.data.local.PrayerScheduleDao
import dev.adityacprtm.voco.data.local.VocoDatabase
import dev.adityacprtm.voco.data.repository.PrayerRepositoryImpl
import dev.adityacprtm.voco.data.repository.SettingsRepositoryImpl
import dev.adityacprtm.voco.domain.repository.PrayerRepository
import dev.adityacprtm.voco.domain.repository.SettingsRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VocoDatabase =
        Room.databaseBuilder(
            context,
            VocoDatabase::class.java,
            VocoDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun providePrayerScheduleDao(db: VocoDatabase): PrayerScheduleDao = db.prayerScheduleDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPrayerRepository(impl: PrayerRepositoryImpl): PrayerRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
