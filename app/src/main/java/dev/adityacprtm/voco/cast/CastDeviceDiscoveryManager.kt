package dev.adityacprtm.voco.cast

import android.content.Context
import androidx.mediarouter.media.MediaRouteSelector
import androidx.mediarouter.media.MediaRouter
import com.google.android.gms.cast.CastDevice as GmsCastDevice
import com.google.android.gms.cast.CastMediaControlIntent
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.adityacprtm.voco.domain.model.CastDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Discovers Google Cast / Nest / Speaker Group devices on the local Wi-Fi subnet via MediaRouter.
 * All MediaRouter calls are dispatched onto Dispatchers.Main as required by AndroidX MediaRouter.
 */
@Singleton
class CastDeviceDiscoveryManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val selector: MediaRouteSelector = MediaRouteSelector.Builder()
        .addControlCategory(
            CastMediaControlIntent.categoryForCast(
                CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID
            )
        )
        .build()

    private val _discoveredDevices = MutableStateFlow<List<CastDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<CastDevice>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private var activeRouter: MediaRouter? = null
    private var discoveryRefCount: Int = 0

    private val routeCallback = object : MediaRouter.Callback() {
        override fun onRouteAdded(router: MediaRouter, route: MediaRouter.RouteInfo) = refreshRoutes(router)
        override fun onRouteRemoved(router: MediaRouter, route: MediaRouter.RouteInfo) = refreshRoutes(router)
        override fun onRouteChanged(router: MediaRouter, route: MediaRouter.RouteInfo) = refreshRoutes(router)
        override fun onRouteSelected(router: MediaRouter, route: MediaRouter.RouteInfo, reason: Int) = refreshRoutes(router)
        override fun onRouteUnselected(router: MediaRouter, route: MediaRouter.RouteInfo, reason: Int) = refreshRoutes(router)
    }

    suspend fun startDiscovery() = withContext(Dispatchers.Main) {
        val router = MediaRouter.getInstance(context)
        activeRouter = router
        discoveryRefCount += 1
        router.removeCallback(routeCallback)
        router.addCallback(
            selector,
            routeCallback,
            MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN or MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY
        )
        _isScanning.value = true
        refreshRoutes(router)
    }

    suspend fun stopDiscovery() = withContext(Dispatchers.Main) {
        discoveryRefCount = (discoveryRefCount - 1).coerceAtLeast(0)
        if (discoveryRefCount == 0) {
            activeRouter?.removeCallback(routeCallback)
            _isScanning.value = false
        }
    }

    suspend fun findRoute(
        routeId: String,
        deviceName: String? = null
    ): MediaRouter.RouteInfo? = withContext(Dispatchers.Main) {
        val router = MediaRouter.getInstance(context)
        val matchingRoutes = router.routes.filter { !it.isDefault && it.matchesSelector(selector) }

        matchingRoutes.firstOrNull { it.id == routeId }?.let { return@withContext it }

        val savedDeviceId = routeId.substringAfterLast(':', missingDelimiterValue = "")
        if (savedDeviceId.isNotBlank()) {
            matchingRoutes.firstOrNull { route ->
                GmsCastDevice.getFromBundle(route.extras)?.deviceId == savedDeviceId
            }?.let { return@withContext it }
        }

        if (!deviceName.isNullOrBlank()) {
            matchingRoutes.firstOrNull { route ->
                route.name.equals(deviceName, ignoreCase = true)
            }?.let { return@withContext it }
        }

        null
    }

    suspend fun selectRoute(route: MediaRouter.RouteInfo) = withContext(Dispatchers.Main) {
        MediaRouter.getInstance(context).selectRoute(route)
    }

    suspend fun unselectToDefault() = withContext(Dispatchers.Main) {
        MediaRouter.getInstance(context).unselect(MediaRouter.UNSELECT_REASON_DISCONNECTED)
    }

    suspend fun getDiscoveredRouteSummary(): String = withContext(Dispatchers.Main) {
        val router = MediaRouter.getInstance(context)
        val routes = router.routes.filter { !it.isDefault && it.matchesSelector(selector) }
        if (routes.isEmpty()) {
            "none"
        } else {
            routes.joinToString { "${it.name} (selected=${it.isSelected}, id=${it.id})" }
        }
    }

    private fun refreshRoutes(router: MediaRouter) {
        val devices = router.routes
            .filter { !it.isDefault && it.matchesSelector(selector) }
            .map { route ->
                CastDevice(
                    routeId = route.id,
                    name = route.name.orEmpty(),
                    description = route.description.orEmpty(),
                    isConnected = route.isSelected
                )
            }
            .sortedBy { it.name.lowercase() }
        _discoveredDevices.value = devices
    }
}
