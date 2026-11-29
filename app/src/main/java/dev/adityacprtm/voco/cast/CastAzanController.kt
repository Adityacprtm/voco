package dev.adityacprtm.voco.cast

import android.content.Context
import android.os.PowerManager
import android.util.Log
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Automates waking a saved Google Cast speaker, capturing its current volume,
 * setting the Azan volume, streaming the local HTTP MP3, waiting for completion,
 * and restoring the speaker's original volume.
 */
@Singleton
class CastAzanController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val discoveryManager: CastDeviceDiscoveryManager
) {
    sealed interface PlaybackResult {
        data object Completed : PlaybackResult
        data class Failed(val reason: String) : PlaybackResult
    }

    suspend fun castAudioAndRestoreVolume(
        targetRouteId: String,
        targetDeviceName: String? = null,
        streamUrl: String,
        title: String,
        targetVolume: Float,
        restoreOriginalVolume: Boolean,
        isTestClip: Boolean
    ): PlaybackResult {
        val castContext = withContext(Dispatchers.Main) {
            runCatching { CastContext.getSharedInstance(context) }.getOrNull()
        } ?: return PlaybackResult.Failed("Google Play Services / Cast SDK unavailable on this device")

        val session = connectToRoute(castContext, targetRouteId, targetDeviceName)
            ?: return PlaybackResult.Failed("Could not connect to saved Cast speaker. Ensure it is online on the same Wi-Fi.")

        var previousVolume: Double? = null
        var previousMute: Boolean? = null
        var activeRemoteClient: RemoteMediaClient? = null
        var wasCancelled = false

        return try {
            withContext(Dispatchers.Main) {
                previousVolume = runCatching { session.volume }.getOrNull()
                previousMute = runCatching { session.isMute }.getOrNull()

                runCatching {
                    session.isMute = false
                    session.volume = targetVolume.toDouble().coerceIn(0.05, 1.0)
                }.onFailure {
                    Log.w(TAG, "Unable to set Cast volume: ${it.message}")
                }
            }

            val remoteClient = withContext(Dispatchers.Main) { session.remoteMediaClient }
                ?: return PlaybackResult.Failed("Cast session started without RemoteMediaClient")
            activeRemoteClient = remoteClient

            loadMedia(remoteClient, streamUrl, title)

            if (isTestClip) {
                delay(TEST_CLIP_DURATION_MS)
                withContext(Dispatchers.Main) {
                    remoteClient.stop()
                }
            } else {
                awaitPlaybackCompletion(remoteClient)
            }

            PlaybackResult.Completed
        } catch (e: CancellationException) {
            wasCancelled = true
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Cast Azan playback failed", e)
            PlaybackResult.Failed(e.message ?: "Unexpected Cast playback error")
        } finally {
            withContext(Dispatchers.Main + NonCancellable) {
                var needsFlush = false
                if (wasCancelled) {
                    runCatching { activeRemoteClient?.stop() }
                    needsFlush = activeRemoteClient != null
                }
                val volumeToRestore = previousVolume
                if (restoreOriginalVolume && volumeToRestore != null) {
                    runCatching {
                        session.volume = volumeToRestore
                        previousMute?.let { session.isMute = it }
                        Log.i(TAG, "Restored Cast volume to $volumeToRestore (mute=$previousMute)")
                    }.onFailure {
                        Log.w(TAG, "Failed to restore original Cast volume: ${it.message}")
                    }
                    needsFlush = true
                }
                if (needsFlush) {
                    delay(VOLUME_RESTORE_FLUSH_MS)
                }
                // Release the Cast session cleanly so no stale route/session lingers during idle
                runCatching {
                    castContext.sessionManager.endCurrentSession(false)
                }.onFailure {
                    Log.w(TAG, "Failed to end Cast session cleanly: ${it.message}")
                }
            }
        }
    }

    private suspend fun connectToRoute(
        castContext: CastContext,
        targetRouteId: String,
        targetDeviceName: String?
    ): CastSession? {
        // Google Play Services Cast DiscoveryManager sets activeScanWithScreenOff=false
        // and skips mDNS discovery while the display is off. Briefly wake / hold the screen
        // only during discovery/connect, then release immediately once connected.
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wasInteractive = pm?.isInteractive ?: true
        val screenWakeLock = acquireScreenWakeLock(pm, wakeScreen = !wasInteractive)
        try {
            if (!wasInteractive && pm != null) {
                val wokeUp = awaitScreenInteractive(pm)
                Log.i(TAG, "Screen wake check before Cast discovery: isInteractive=$wokeUp")
                if (wokeUp) {
                    delay(GMS_SCREEN_ON_BROADCAST_DELAY_MS)
                }
            }
            for (attempt in 1..MAX_CONNECT_ATTEMPTS) {
                checkExistingSession(castContext, targetRouteId, targetDeviceName)?.let { return it }

                Log.i(TAG, "Cast connect attempt $attempt/$MAX_CONNECT_ATTEMPTS for routeId=$targetRouteId name=$targetDeviceName")
                val session = attemptConnectOnce(castContext, targetRouteId, targetDeviceName)
                if (session != null) return session
                if (attempt < MAX_CONNECT_ATTEMPTS) {
                    delay(RETRY_BACKOFF_MS)
                }
            }
            return null
        } finally {
            screenWakeLock?.let { lock ->
                if (lock.isHeld) {
                    runCatching { lock.release() }
                        .onSuccess { Log.d(TAG, "Released Cast discovery screen WakeLock") }
                        .onFailure { Log.w(TAG, "Failed to release screen WakeLock: ${it.message}") }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun acquireScreenWakeLock(pm: PowerManager?, wakeScreen: Boolean): PowerManager.WakeLock? {
        if (pm == null) return null
        val flags = if (wakeScreen) {
            PowerManager.SCREEN_DIM_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP
        } else {
            PowerManager.SCREEN_DIM_WAKE_LOCK
        }
        return runCatching {
            pm.newWakeLock(flags, "voco:CastDiscoveryScreenWakeLock").apply {
                setReferenceCounted(false)
                acquire(SCREEN_WAKE_LOCK_TIMEOUT_MS)
            }.also {
                Log.i(TAG, "Acquired brief screen WakeLock (wakeScreen=$wakeScreen) for Cast discovery")
            }
        }.onFailure {
            Log.w(TAG, "Unable to acquire screen WakeLock: ${it.message}")
        }.getOrNull()
    }

    private suspend fun awaitScreenInteractive(pm: PowerManager): Boolean {
        val woke = withTimeoutOrNull(SCREEN_WAKE_POLL_TIMEOUT_MS) {
            while (!pm.isInteractive) {
                delay(SCREEN_WAKE_POLL_INTERVAL_MS)
            }
            true
        }
        return woke == true
    }

    private suspend fun checkExistingSession(
        castContext: CastContext,
        targetRouteId: String,
        targetDeviceName: String?
    ): CastSession? {
        val targetDeviceId = targetRouteId.substringAfterLast(':', missingDelimiterValue = "")
        val (reusableSession, shouldResetExisting) = withContext(Dispatchers.Main) {
            val currentSession = castContext.sessionManager.currentCastSession
            if (currentSession == null || !currentSession.isConnected) {
                return@withContext Pair<CastSession?, Boolean>(null, false)
            }
            val connectedDevice = currentSession.castDevice
            val matchesTarget = connectedDevice != null && (
                (targetDeviceId.isNotBlank() && connectedDevice.deviceId == targetDeviceId) ||
                    (!targetDeviceName.isNullOrBlank() && connectedDevice.friendlyName.equals(targetDeviceName, ignoreCase = true))
                )
            if (matchesTarget) {
                Log.i(TAG, "Reusing active CastSession for ${connectedDevice.friendlyName}")
                Pair(currentSession, false)
            } else {
                Log.i(TAG, "Ending active CastSession (${connectedDevice?.friendlyName}) before connecting to $targetDeviceName")
                castContext.sessionManager.endCurrentSession(false)
                Pair(null, true)
            }
        }
        if (shouldResetExisting) {
            delay(ROUTE_RESET_DELAY_MS)
        }
        return reusableSession
    }

    private suspend fun attemptConnectOnce(
        castContext: CastContext,
        targetRouteId: String,
        targetDeviceName: String?
    ): CastSession? {
        discoveryManager.startDiscovery()
        try {
            var route = withTimeoutOrNull(ROUTE_DISCOVERY_TIMEOUT_MS) {
                var found = discoveryManager.findRoute(targetRouteId, targetDeviceName)
                while (found == null) {
                    delay(500)
                    found = discoveryManager.findRoute(targetRouteId, targetDeviceName)
                }
                found
            } ?: run {
                val summary = discoveryManager.getDiscoveredRouteSummary()
                Log.w(TAG, "Route discovery timed out after ${ROUTE_DISCOVERY_TIMEOUT_MS}ms. Discovered routes: $summary")
                return null
            }

            val wasSelected = withContext(Dispatchers.Main) { route.isSelected }
            Log.i(TAG, "Found Cast route: name=${route.name}, id=${route.id}, selected=$wasSelected")

            // If MediaRouter still considers the route selected without an active CastSession,
            // selectRoute() is a no-op; reset to default route first so a fresh session starts.
            if (wasSelected) {
                Log.w(TAG, "Route is already selected without an active session; resetting route before re-selecting")
                discoveryManager.unselectToDefault()
                delay(ROUTE_RESET_DELAY_MS)
                route = discoveryManager.findRoute(targetRouteId, targetDeviceName) ?: route
            }

            val sessionDeferred = CompletableDeferred<CastSession?>()
            val listener = object : SessionManagerListener<CastSession> {
                override fun onSessionStarting(session: CastSession) {
                    Log.d(TAG, "Cast session starting...")
                }
                override fun onSessionStarted(session: CastSession, sessionId: String) {
                    Log.i(TAG, "Cast session started: $sessionId")
                    sessionDeferred.complete(session)
                }
                override fun onSessionStartFailed(session: CastSession, error: Int) {
                    Log.e(TAG, "Cast session start failed with error=$error")
                    sessionDeferred.complete(null)
                }
                override fun onSessionEnding(session: CastSession) = Unit
                override fun onSessionEnded(session: CastSession, error: Int) = Unit
                override fun onSessionResuming(session: CastSession, sessionId: String) {
                    Log.d(TAG, "Cast session resuming: $sessionId")
                }
                override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
                    Log.i(TAG, "Cast session resumed (wasSuspended=$wasSuspended)")
                    sessionDeferred.complete(session)
                }
                override fun onSessionResumeFailed(session: CastSession, error: Int) {
                    Log.e(TAG, "Cast session resume failed with error=$error")
                    sessionDeferred.complete(null)
                }
                override fun onSessionSuspended(session: CastSession, reason: Int) = Unit
            }

            withContext(Dispatchers.Main) {
                castContext.sessionManager.addSessionManagerListener(listener, CastSession::class.java)
                discoveryManager.selectRoute(route)
            }

            return try {
                val connected = withTimeoutOrNull(SESSION_CONNECT_TIMEOUT_MS) { sessionDeferred.await() }
                if (connected == null) {
                    Log.w(TAG, "Cast session connect returned null or timed out after ${SESSION_CONNECT_TIMEOUT_MS}ms")
                }
                connected
            } finally {
                withContext(Dispatchers.Main + NonCancellable) {
                    castContext.sessionManager.removeSessionManagerListener(listener, CastSession::class.java)
                }
            }
        } finally {
            withContext(NonCancellable) {
                discoveryManager.stopDiscovery()
            }
        }
    }

    private suspend fun loadMedia(
        remoteClient: RemoteMediaClient,
        streamUrl: String,
        title: String
    ) = withContext(Dispatchers.Main) {
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_MUSIC_TRACK).apply {
            putString(MediaMetadata.KEY_TITLE, title)
            putString(MediaMetadata.KEY_ARTIST, "Voco Smart Azan")
        }

        val mediaInfo = MediaInfo.Builder(streamUrl)
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setContentType("audio/mpeg")
            .setMetadata(metadata)
            .build()

        val requestData = MediaLoadRequestData.Builder()
            .setMediaInfo(mediaInfo)
            .setAutoplay(true)
            .build()

        remoteClient.load(requestData)
    }

    private suspend fun awaitPlaybackCompletion(remoteClient: RemoteMediaClient) {
        val completed = CompletableDeferred<Unit>()
        var sawPlaybackStart = false

        val callback = object : RemoteMediaClient.Callback() {
            override fun onStatusUpdated() {
                val status = remoteClient.mediaStatus ?: return
                when (status.playerState) {
                    MediaStatus.PLAYER_STATE_PLAYING,
                    MediaStatus.PLAYER_STATE_BUFFERING -> {
                        sawPlaybackStart = true
                    }
                    MediaStatus.PLAYER_STATE_IDLE -> {
                        val reason = status.idleReason
                        val finished = reason == MediaStatus.IDLE_REASON_FINISHED ||
                            reason == MediaStatus.IDLE_REASON_CANCELED ||
                            reason == MediaStatus.IDLE_REASON_INTERRUPTED ||
                            reason == MediaStatus.IDLE_REASON_ERROR
                        if (reason == MediaStatus.IDLE_REASON_ERROR || (sawPlaybackStart && finished)) {
                            completed.complete(Unit)
                        }
                    }
                }
            }
        }

        withContext(Dispatchers.Main) {
            remoteClient.registerCallback(callback)
        }

        try {
            val finishedInTime = withTimeoutOrNull(MAX_AZAN_PLAYBACK_MS) {
                completed.await()
            }
            if (finishedInTime == null) {
                Log.w(TAG, "Playback completion wait timed out after ${MAX_AZAN_PLAYBACK_MS}ms")
            }
        } finally {
            withContext(Dispatchers.Main + NonCancellable) {
                remoteClient.unregisterCallback(callback)
            }
        }
    }

    companion object {
        private const val TAG = "CastAzanController"
        private const val MAX_CONNECT_ATTEMPTS = 2
        private const val ROUTE_DISCOVERY_TIMEOUT_MS = 20_000L
        private const val SESSION_CONNECT_TIMEOUT_MS = 15_000L
        private const val ROUTE_RESET_DELAY_MS = 400L
        private const val SCREEN_WAKE_POLL_TIMEOUT_MS = 2_000L
        private const val SCREEN_WAKE_POLL_INTERVAL_MS = 100L
        private const val GMS_SCREEN_ON_BROADCAST_DELAY_MS = 250L
        private const val SCREEN_WAKE_LOCK_TIMEOUT_MS = 85_000L
        private const val RETRY_BACKOFF_MS = 1_500L
        private const val VOLUME_RESTORE_FLUSH_MS = 300L
        private const val TEST_CLIP_DURATION_MS = 10_000L
        private const val MAX_AZAN_PLAYBACK_MS = 7 * 60 * 1_000L
    }
}
