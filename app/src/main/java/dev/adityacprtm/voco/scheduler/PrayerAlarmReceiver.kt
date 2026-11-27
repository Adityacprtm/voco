package dev.adityacprtm.voco.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.usecase.SyncAndSchedulePrayersUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PrayerAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var syncAndSchedulePrayers: SyncAndSchedulePrayersUseCase

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_TRIGGER_AZAN) return

        val prayerType = PrayerType.fromNameOrNull(intent.getStringExtra(EXTRA_PRAYER_TYPE))
        if (prayerType == null) {
            Log.w(TAG, "Received alarm intent with unknown prayer type")
            return
        }

        Log.i(TAG, "Exact alarm fired for ${prayerType.displayName}")

        // 1. Immediately start Foreground Service to stream Azan to Google Cast
        val serviceIntent = AzanPlaybackService.createPlayAzanIntent(context, prayerType)
        ContextCompat.startForegroundService(context, serviceIntent)

        // 2. Reschedule next occurrence (tomorrow's slot for this prayer)
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                syncAndSchedulePrayers(forceRemoteSync = false)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "PrayerAlarmReceiver"
        const val ACTION_TRIGGER_AZAN = "dev.adityacprtm.voco.action.TRIGGER_AZAN"
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"
    }
}
