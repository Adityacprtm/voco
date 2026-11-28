package dev.adityacprtm.voco.scheduler

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import dagger.hilt.android.AndroidEntryPoint
import dev.adityacprtm.voco.MainActivity
import dev.adityacprtm.voco.R
import dev.adityacprtm.voco.cast.CastAzanController
import dev.adityacprtm.voco.cast.LocalAudioHttpServer
import dev.adityacprtm.voco.cast.NetworkAndHealthInspector
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground mediaPlayback service that keeps Voco alive during active Google Cast streaming.
 * Spins up the embedded Ktor CIO HTTP server, wakes the saved Nest/Cast speaker, sets volume,
 * streams the Azan MP3, restores original speaker volume, and shuts down cleanly.
 */
@AndroidEntryPoint
class AzanPlaybackService : Service() {

    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var localAudioServer: LocalAudioHttpServer
    @Inject lateinit var castAzanController: CastAzanController
    @Inject lateinit var networkInspector: NetworkAndHealthInspector

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var activePlaybackJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }
            ACTION_PLAY_AZAN -> {
                val prayer = PrayerType.fromNameOrNull(intent.getStringExtra(EXTRA_PRAYER_TYPE))
                    ?: PrayerType.DZUHUR
                startForegroundWithStatus("Preparing Azan ${prayer.displayName}...")
                launchCastPlayback(prayer = prayer, isTestClip = false, startId = startId)
            }
            ACTION_TEST_CAST -> {
                startForegroundWithStatus("Testing Voco Cast connection...")
                launchCastPlayback(prayer = PrayerType.DZUHUR, isTestClip = true, startId = startId)
            }
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun launchCastPlayback(prayer: PrayerType, isTestClip: Boolean, startId: Int) {
        val previousJob = activePlaybackJob
        val currentJob = serviceScope.launch(start = CoroutineStart.LAZY) {
            previousJob?.cancelAndJoin()
            acquireLocks()
            try {
                val settings = settingsRepository.getCurrentSettings()
                val routeId = settings.savedCastRouteId
                val deviceName = settings.savedCastDeviceName ?: "Google Cast Speaker"

                if (routeId.isNullOrBlank()) {
                    publishState(PlaybackUiState.Error("No Cast speaker selected. Choose one on the dashboard."))
                    return@launch
                }

                val lanIp = awaitLocalWifiIpAddress()
                if (lanIp.isNullOrBlank()) {
                    publishState(PlaybackUiState.Error("Wi-Fi disconnected. Cannot stream audio over LAN."))
                    return@launch
                }

                val label = if (isTestClip) "Test Cast (10s)" else "Azan ${prayer.displayName}"
                publishState(PlaybackUiState.Casting("$label → $deviceName"))
                updateNotification("Casting $label to $deviceName")

                localAudioServer.configureAudioSources(
                    regularUri = settings.customRegularAudioUri,
                    fajrUri = settings.customFajrAudioUri
                )
                localAudioServer.start()

                val streamUrl = localAudioServer.buildStreamUrl(
                    lanIp = lanIp,
                    isFajr = !isTestClip && prayer.isFajr
                )

                val result = castAzanController.castAudioAndRestoreVolume(
                    targetRouteId = routeId,
                    targetDeviceName = settings.savedCastDeviceName,
                    streamUrl = streamUrl,
                    title = if (isTestClip) "Voco Test Clip" else "Azan ${prayer.displayName}",
                    targetVolume = settings.azanVolume,
                    restoreOriginalVolume = settings.restoreOriginalVolume,
                    isTestClip = isTestClip
                )

                when (result) {
                    is CastAzanController.PlaybackResult.Completed -> {
                        Log.i(TAG, "$label completed on $deviceName")
                        publishState(PlaybackUiState.Idle)
                    }
                    is CastAzanController.PlaybackResult.Failed -> {
                        Log.e(TAG, "$label failed: ${result.reason}")
                        publishState(PlaybackUiState.Error(result.reason))
                    }
                }
            } finally {
                if (activePlaybackJob === coroutineContext[Job]) {
                    localAudioServer.stop()
                    releaseLocks()
                    stopSelf(startId)
                }
            }
        }
        activePlaybackJob = currentJob
        currentJob.start()
    }

    private suspend fun awaitLocalWifiIpAddress(): String? {
        repeat(WIFI_WAKE_RETRIES) { attempt ->
            networkInspector.getLocalWifiIpAddress()?.let { return it }
            if (attempt < WIFI_WAKE_RETRIES - 1) {
                delay(WIFI_WAKE_POLL_MS)
            }
        }
        return null
    }

    private fun stopPlaybackAndSelf() {
        activePlaybackJob?.cancel()
        localAudioServer.stop()
        releaseLocks()
        publishState(PlaybackUiState.Idle)
        stopSelf()
    }

    private fun startForegroundWithStatus(contentText: String) {
        val notification = buildNotification(contentText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(contentText: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(contentText))
    }

    private fun buildNotification(contentText: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AzanPlaybackService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("Voco Smart Azan")
            .setContentText(contentText)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopIntent)
            .build()
    }

    private fun ensureNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_azan_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_azan_desc)
        }
        nm.createNotificationChannel(channel)
    }

    @Synchronized
    private fun acquireLocks() {
        releaseLocks()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "voco:AzanCastWakeLock").apply {
            setReferenceCounted(false)
            acquire(10 * 60 * 1_000L) // 10-minute safety ceiling
        }

        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        if (wifiManager != null) {
            val wifiMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY
            } else {
                @Suppress("DEPRECATION")
                WifiManager.WIFI_MODE_FULL_HIGH_PERF
            }
            wifiLock = runCatching {
                wifiManager.createWifiLock(wifiMode, "voco:AzanCastWifiLock").apply {
                    setReferenceCounted(false)
                    acquire()
                }
            }.onFailure {
                Log.w(TAG, "Unable to acquire WifiLock: ${it.message}")
            }.getOrNull()

            multicastLock = runCatching {
                wifiManager.createMulticastLock("voco:AzanCastMulticastLock").apply {
                    setReferenceCounted(false)
                    acquire()
                }
            }.onFailure {
                Log.w(TAG, "Unable to acquire MulticastLock: ${it.message}")
            }.getOrNull()
        }
    }

    @Synchronized
    private fun releaseLocks() {
        multicastLock?.let { if (it.isHeld) runCatching { it.release() } }
        multicastLock = null
        wifiLock?.let { if (it.isHeld) runCatching { it.release() } }
        wifiLock = null
        wakeLock?.let { if (it.isHeld) runCatching { it.release() } }
        wakeLock = null
    }

    override fun onDestroy() {
        activePlaybackJob?.cancel()
        serviceScope.cancel()
        localAudioServer.stop()
        releaseLocks()
        super.onDestroy()
    }

    sealed interface PlaybackUiState {
        data object Idle : PlaybackUiState
        data class Casting(val message: String) : PlaybackUiState
        data class Error(val message: String) : PlaybackUiState
    }

    companion object {
        private const val TAG = "AzanPlaybackService"
        private const val CHANNEL_ID = "voco_azan_playback"
        private const val NOTIFICATION_ID = 4001
        private const val WIFI_WAKE_RETRIES = 10
        private const val WIFI_WAKE_POLL_MS = 500L

        const val ACTION_PLAY_AZAN = "dev.adityacprtm.voco.action.PLAY_AZAN"
        const val ACTION_TEST_CAST = "dev.adityacprtm.voco.action.TEST_CAST"
        const val ACTION_STOP = "dev.adityacprtm.voco.action.STOP_CAST"
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"

        private val _playbackState = MutableStateFlow<PlaybackUiState>(PlaybackUiState.Idle)
        val playbackState: StateFlow<PlaybackUiState> = _playbackState.asStateFlow()

        private fun publishState(state: PlaybackUiState) {
            _playbackState.value = state
        }

        fun clearError() {
            if (_playbackState.value is PlaybackUiState.Error) {
                _playbackState.value = PlaybackUiState.Idle
            }
        }

        fun createPlayAzanIntent(context: Context, prayer: PrayerType): Intent =
            Intent(context, AzanPlaybackService::class.java).apply {
                action = ACTION_PLAY_AZAN
                putExtra(EXTRA_PRAYER_TYPE, prayer.name)
            }

        fun createTestCastIntent(context: Context): Intent =
            Intent(context, AzanPlaybackService::class.java).apply {
                action = ACTION_TEST_CAST
            }

        fun createStopIntent(context: Context): Intent =
            Intent(context, AzanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
    }
}
