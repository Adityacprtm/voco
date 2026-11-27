package dev.adityacprtm.voco.cast

import android.content.Context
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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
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
        streamUrl: String,
        title: String,
        targetVolume: Float,
        restoreOriginalVolume: Boolean,
        isTestClip: Boolean
    ): PlaybackResult {
        val castContext = withContext(Dispatchers.Main) {
            runCatching { CastContext.getSharedInstance(context) }.getOrNull()
        } ?: return PlaybackResult.Failed("Google Play Services / Cast SDK unavailable on this device")

        val session = connectToRoute(castContext, targetRouteId)
            ?: return PlaybackResult.Failed("Could not connect to saved Cast speaker. Ensure it is online on the same Wi-Fi.")

        var previousVolume: Double? = null
        var previousMute: Boolean? = null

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
        } catch (e: Exception) {
            Log.e(TAG, "Cast Azan playback failed", e)
            PlaybackResult.Failed(e.message ?: "Unexpected Cast playback error")
        } finally {
            if (restoreOriginalVolume && previousVolume != null) {
                withContext(Dispatchers.Main) {
                    runCatching {
                        session.volume = previousVolume!!
                        previousMute?.let { session.isMute = it }
                        Log.i(TAG, "Restored Cast volume to $previousVolume (mute=$previousMute)")
                    }.onFailure {
                        Log.w(TAG, "Failed to restore original Cast volume: ${it.message}")
                    }
                }
            }
        }
    }

    private suspend fun connectToRoute(
        castContext: CastContext,
        targetRouteId: String
    ): CastSession? {
        val currentSession = withContext(Dispatchers.Main) {
            castContext.sessionManager.currentCastSession
        }
        if (currentSession != null && currentSession.isConnected) {
            return currentSession
        }

        discoveryManager.startDiscovery()
        try {
            // Wait up to 12 seconds for mDNS route discovery to find the saved Nest speaker
            val route = withTimeoutOrNull(ROUTE_DISCOVERY_TIMEOUT_MS) {
                var found = discoveryManager.findRouteById(targetRouteId)
                while (found == null) {
                    delay(500)
                    found = discoveryManager.findRouteById(targetRouteId)
                }
                found
            } ?: return null

            val sessionDeferred = CompletableDeferred<CastSession?>()
            val listener = object : SessionManagerListener<CastSession> {
                override fun onSessionStarting(session: CastSession) = Unit
                override fun onSessionStarted(session: CastSession, sessionId: String) {
                    sessionDeferred.complete(session)
                }
                override fun onSessionStartFailed(session: CastSession, error: Int) {
                    sessionDeferred.complete(null)
                }
                override fun onSessionEnding(session: CastSession) = Unit
                override fun onSessionEnded(session: CastSession, error: Int) = Unit
                override fun onSessionResuming(session: CastSession, sessionId: String) = Unit
                override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
                    sessionDeferred.complete(session)
                }
                override fun onSessionResumeFailed(session: CastSession, error: Int) {
                    sessionDeferred.complete(null)
                }
                override fun onSessionSuspended(session: CastSession, reason: Int) = Unit
            }

            withContext(Dispatchers.Main) {
                castContext.sessionManager.addSessionManagerListener(listener, CastSession::class.java)
                discoveryManager.selectRoute(route)
            }

            return try {
                withTimeoutOrNull(SESSION_CONNECT_TIMEOUT_MS) { sessionDeferred.await() }
            } finally {
                withContext(Dispatchers.Main) {
                    castContext.sessionManager.removeSessionManagerListener(listener, CastSession::class.java)
                }
            }
        } finally {
            discoveryManager.stopDiscovery()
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
                        if (sawPlaybackStart && finished) {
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
            withTimeout(MAX_AZAN_PLAYBACK_MS) {
                completed.await()
            }
        } finally {
            withContext(Dispatchers.Main) {
                remoteClient.unregisterCallback(callback)
            }
        }
    }

    companion object {
        private const val TAG = "CastAzanController"
        private const val ROUTE_DISCOVERY_TIMEOUT_MS = 12_000L
        private const val SESSION_CONNECT_TIMEOUT_MS = 15_000L
        private const val TEST_CLIP_DURATION_MS = 10_000L
        private const val MAX_AZAN_PLAYBACK_MS = 7 * 60 * 1_000L
    }
}
