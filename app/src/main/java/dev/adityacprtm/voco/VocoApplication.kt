package dev.adityacprtm.voco

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import dev.adityacprtm.voco.scheduler.DailyScheduleSyncWorker
import javax.inject.Inject

@HiltAndroidApp
class VocoApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        DailyScheduleSyncWorker.enqueuePeriodic(this)
    }
}
