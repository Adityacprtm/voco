package dev.adityacprtm.voco.cast

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.adityacprtm.voco.R
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.cio.CIOApplicationEngine
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.partialcontent.PartialContent
import io.ktor.server.response.respondBytes
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Embedded Ktor CIO HTTP server that serves local raw or SAF-selected MP3 files over LAN
 * with HTTP Range (PartialContent) support required by Google Cast / Nest receivers.
 */
@Singleton
class LocalAudioHttpServer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null
    private var boundPort: Int = DEFAULT_PORT

    @Volatile
    private var customRegularUri: String? = null

    @Volatile
    private var customFajrUri: String? = null

    fun configureAudioSources(regularUri: String?, fajrUri: String?) {
        customRegularUri = regularUri
        customFajrUri = fajrUri
    }

    @Synchronized
    fun start(port: Int = DEFAULT_PORT): Int {
        if (server != null) return boundPort

        val candidatePorts = (port..(port + 10))
        val selectedPort = candidatePorts.firstNotNullOfOrNull { tryStartOnPort(it) }
            ?: throw IOException("Unable to bind LocalAudioHttpServer on ports $port..${port + 10}")
        boundPort = selectedPort
        Log.i(TAG, "LocalAudioHttpServer listening on 0.0.0.0:$boundPort")
        return boundPort
    }

    private fun tryStartOnPort(port: Int): Int? = runCatching {
        val instance = embeddedServer(CIO, host = "0.0.0.0", port = port) {
            install(PartialContent)
            routing {
                get("/health") {
                    call.respondText("OK", ContentType.Text.Plain, HttpStatusCode.OK)
                }
                get("/audio/regular.mp3") {
                    val bytes = readAudioBytes(customRegularUri, R.raw.azan_regular)
                    call.respondBytes(bytes = bytes, contentType = ContentType.Audio.MPEG)
                }
                get("/audio/fajr.mp3") {
                    val bytes = readAudioBytes(customFajrUri, R.raw.azan_fajr)
                    call.respondBytes(bytes = bytes, contentType = ContentType.Audio.MPEG)
                }
            }
        }
        instance.start(wait = false)
        server = instance
        if (port != 0) port else DEFAULT_PORT
    }.onFailure {
        Log.w(TAG, "Failed to bind Ktor CIO on port $port: ${it.message}")
    }.getOrNull()

    fun buildStreamUrl(lanIp: String, isFajr: Boolean): String {
        val path = if (isFajr) "/audio/fajr.mp3" else "/audio/regular.mp3"
        return "http://$lanIp:$boundPort$path?t=${System.currentTimeMillis()}"
    }

    @Synchronized
    fun stop() {
        server?.stop(gracePeriodMillis = 500, timeoutMillis = 1_500)
        server = null
        Log.i(TAG, "LocalAudioHttpServer stopped")
    }

    private fun readAudioBytes(customUriString: String?, fallbackRawResId: Int): ByteArray {
        if (!customUriString.isNullOrBlank()) {
            runCatching {
                val uri = Uri.parse(customUriString)
                context.contentResolver.openInputStream(uri)?.use { return it.readBytes() }
            }.onFailure {
                Log.w(TAG, "Custom audio URI unreadable ($customUriString), falling back to bundled asset", it)
            }
        }
        return context.resources.openRawResource(fallbackRawResId).use { it.readBytes() }
    }

    companion object {
        private const val TAG = "LocalAudioHttpServer"
        const val DEFAULT_PORT = 8765
    }
}
