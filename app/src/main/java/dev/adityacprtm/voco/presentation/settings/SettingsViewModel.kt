package dev.adityacprtm.voco.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.adityacprtm.voco.domain.model.CityOption
import dev.adityacprtm.voco.domain.model.VocoSettings
import dev.adityacprtm.voco.domain.repository.PrayerRepository
import dev.adityacprtm.voco.domain.repository.SettingsRepository
import dev.adityacprtm.voco.domain.usecase.SyncAndSchedulePrayersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: VocoSettings = VocoSettings(),
    val cityQuery: String = "",
    val cityResults: List<CityOption> = emptyList(),
    val isSearchingCities: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val prayerRepository: PrayerRepository,
    private val syncAndSchedulePrayers: SyncAndSchedulePrayersUseCase
) : ViewModel() {

    private val cityQueryFlow = MutableStateFlow("")
    private val cityResultsFlow = MutableStateFlow<List<CityOption>>(emptyList())
    private val isSearchingFlow = MutableStateFlow(false)
    private val messageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        cityQueryFlow,
        cityResultsFlow,
        isSearchingFlow,
        messageFlow
    ) { settings, query, results, searching, msg ->
        SettingsUiState(
            settings = settings,
            cityQuery = query,
            cityResults = results,
            isSearchingCities = searching,
            message = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun onCityQueryChange(query: String) {
        cityQueryFlow.value = query
        if (query.trim().length < 2) {
            cityResultsFlow.value = emptyList()
            return
        }
        viewModelScope.launch {
            isSearchingFlow.value = true
            prayerRepository.searchIndonesianCities(query)
                .onSuccess { cityResultsFlow.value = it }
                .onFailure { messageFlow.value = "City search failed: ${it.message}" }
            isSearchingFlow.value = false
        }
    }

    fun selectCity(city: CityOption) {
        viewModelScope.launch {
            settingsRepository.updateCity(city.id, city.name)
            cityQueryFlow.value = ""
            cityResultsFlow.value = emptyList()
            syncAndSchedulePrayers(forceRemoteSync = true)
            messageFlow.value = "Location updated to ${city.name}"
        }
    }

    fun updateCoordinates(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            settingsRepository.updateCoordinates(latitude, longitude)
            syncAndSchedulePrayers(forceRemoteSync = true)
            messageFlow.value = "Fallback coordinates saved"
        }
    }

    fun updateAzanVolume(volume: Float) {
        viewModelScope.launch {
            settingsRepository.updateAzanVolume(volume)
        }
    }

    fun updateRestoreOriginalVolume(restore: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateRestoreOriginalVolume(restore)
        }
    }

    fun updateCustomRegularAudio(uri: String?) {
        viewModelScope.launch {
            settingsRepository.updateCustomRegularAudioUri(uri)
            messageFlow.value = if (uri == null) "Regular Azan reset to built-in MP3"
            else "Custom regular Azan audio saved"
        }
    }

    fun updateCustomFajrAudio(uri: String?) {
        viewModelScope.launch {
            settingsRepository.updateCustomFajrAudioUri(uri)
            messageFlow.value = if (uri == null) "Fajr Azan reset to built-in MP3"
            else "Custom Fajr Azan audio saved"
        }
    }

    fun dismissMessage() {
        messageFlow.value = null
    }
}
