package dev.adityacprtm.voco.presentation.dashboard

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.adityacprtm.voco.cast.CastDeviceDiscoveryManager
import dev.adityacprtm.voco.cast.NetworkAndHealthInspector
import dev.adityacprtm.voco.domain.model.CastDevice
import dev.adityacprtm.voco.domain.model.DailyPrayerSchedule
import dev.adityacprtm.voco.domain.model.DeviceHealthStatus
import dev.adityacprtm.voco.domain.model.NextPrayerInfo
import dev.adityacprtm.voco.domain.model.PrayerType
import dev.adityacprtm.voco.domain.model.VocoSettings
import dev.adityacprtm.voco.domain.repository.PrayerRepository
import dev.adityacprtm.voco.domain.repository.SettingsRepository
import dev.adityacprtm.voco.domain.usecase.CalculateNextPrayerUseCase
import dev.adityacprtm.voco.domain.usecase.SyncAndSchedulePrayersUseCase
import dev.adityacprtm.voco.scheduler.AzanPlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

data class DashboardUiState(
    val settings: VocoSettings = VocoSettings(),
    val todaySchedule: DailyPrayerSchedule? = null,
    val nextPrayer: NextPrayerInfo? = null,
    val healthStatus: DeviceHealthStatus = DeviceHealthStatus(
        canScheduleExactAlarms = false,
        hasNotificationPermission = false,
        isIgnoringBatteryOptimizations = false,
        isWifiConnected = false,
        localIpAddress = null
    ),
    val playbackState: AzanPlaybackService.PlaybackUiState = AzanPlaybackService.PlaybackUiState.Idle,
    val discoveredDevices: List<CastDevice> = emptyList(),
    val isScanningCast: Boolean = false,
    val showCastPicker: Boolean = false,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val prayerRepository: PrayerRepository,
    private val settingsRepository: SettingsRepository,
    private val calculateNextPrayer: CalculateNextPrayerUseCase,
    private val syncAndSchedulePrayers: SyncAndSchedulePrayersUseCase,
    private val discoveryManager: CastDeviceDiscoveryManager,
    private val healthInspector: NetworkAndHealthInspector
) : ViewModel() {

    private val today: LocalDate get() = LocalDate.now()

    private val tickerFlow = flow {
        while (true) {
            emit(ZonedDateTime.now())
            delay(1_000L)
        }
    }

    private val healthFlow = MutableStateFlow(healthInspector.inspectHealth())
    private val showCastPickerFlow = MutableStateFlow(false)
    private val isSyncingFlow = MutableStateFlow(false)
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    private val scheduleBundleFlow = combine(
        prayerRepository.observeSchedule(today),
        prayerRepository.observeSchedule(today.plusDays(1)),
        settingsRepository.settings,
        tickerFlow
    ) { todaySched, tomorrowSched, settings, now ->
        val next = calculateNextPrayer(todaySched, tomorrowSched, settings, now)
        Triple(todaySched, settings, next)
    }

    private val castBundleFlow = combine(
        discoveryManager.discoveredDevices,
        discoveryManager.isScanning,
        showCastPickerFlow,
        AzanPlaybackService.playbackState
    ) { devices, scanning, showPicker, playback ->
        CastUiBundle(devices, scanning, showPicker, playback)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        scheduleBundleFlow,
        castBundleFlow,
        healthFlow,
        isSyncingFlow,
        statusMessageFlow
    ) { (todaySched, settings, next), cast, health, syncing, message ->
        DashboardUiState(
            settings = settings,
            todaySchedule = todaySched,
            nextPrayer = next,
            healthStatus = health,
            playbackState = cast.playback,
            discoveredDevices = cast.devices,
            isScanningCast = cast.scanning,
            showCastPicker = cast.showPicker,
            isSyncing = syncing,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(healthStatus = healthInspector.inspectHealth())
    )

    init {
        syncSchedules(forceRemote = false)
    }

    fun refreshHealth() {
        healthFlow.value = healthInspector.inspectHealth()
    }

    fun syncSchedules(forceRemote: Boolean = true) {
        viewModelScope.launch {
            isSyncingFlow.value = true
            val result = syncAndSchedulePrayers(forceRemoteSync = forceRemote)
            isSyncingFlow.value = false
            result.onFailure {
                statusMessageFlow.value = "Sync failed (using offline cache): ${it.message}"
            }.onSuccess {
                if (forceRemote) {
                    statusMessageFlow.value = "Prayer schedule synced & exact alarms updated"
                }
            }
        }
    }

    fun togglePrayerEnabled(prayer: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updatePrayerEnabled(prayer, enabled)
            syncAndSchedulePrayers(forceRemoteSync = false)
        }
    }

    fun adjustPrayerOffset(prayer: PrayerType, deltaMinutes: Int) {
        viewModelScope.launch {
            val current = settingsRepository.getCurrentSettings().offsetFor(prayer)
            val updated = (current + deltaMinutes).coerceIn(-15, 15)
            settingsRepository.updatePrayerOffset(prayer, updated)
            syncAndSchedulePrayers(forceRemoteSync = false)
        }
    }

    fun openCastPicker() {
        showCastPickerFlow.value = true
        viewModelScope.launch {
            discoveryManager.startDiscovery()
        }
    }

    fun closeCastPicker() {
        showCastPickerFlow.value = false
        viewModelScope.launch {
            discoveryManager.stopDiscovery()
        }
    }

    fun selectCastDevice(device: CastDevice) {
        viewModelScope.launch {
            settingsRepository.updateSavedCastDevice(device.routeId, device.name)
            closeCastPicker()
            statusMessageFlow.value = "Saved Cast speaker: ${device.name}"
        }
    }

    fun triggerTestCast() {
        val intent = AzanPlaybackService.createTestCastIntent(appContext)
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun stopCast() {
        appContext.startService(AzanPlaybackService.createStopIntent(appContext))
    }

    fun dismissStatusMessage() {
        statusMessageFlow.value = null
        AzanPlaybackService.clearError()
    }

    private data class CastUiBundle(
        val devices: List<CastDevice>,
        val scanning: Boolean,
        val showPicker: Boolean,
        val playback: AzanPlaybackService.PlaybackUiState
    )
}
