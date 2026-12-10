package com.example.viewmodel

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DateTimeHelper
import com.example.data.DateTimeSnapshot
import com.example.data.InstalledAppRecord
import com.example.data.InstalledAppsRepository
import com.example.data.NetworkMonitor
import com.example.data.PrayerTimesCalculator
import com.example.data.PreferencesRepository
import com.example.i18n.AppLanguage
import com.example.i18n.LauncherRowType
import com.example.i18n.LauncherStrings
import com.example.i18n.StringsRepository
import com.example.model.AzkarCatalog
import com.example.model.AzkarDeckType
import com.example.model.CardThemeStyle
import com.example.model.CitiesCatalog
import com.example.model.LauncherAction
import com.example.model.LauncherCardItem
import com.example.model.LauncherPreferences
import com.example.model.NetworkTransport
import com.example.model.PrayerSchedule
import com.example.model.VignetteLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LauncherUiState(
    val preferences: LauncherPreferences = LauncherPreferences(),
    val strings: LauncherStrings = StringsRepository.forLanguage(AppLanguage.ARABIC),
    val dateTime: DateTimeSnapshot = DateTimeHelper.snapshot(AppLanguage.ARABIC, use24Hour = true),
    val networkTransport: NetworkTransport = NetworkTransport.WIFI,
    val prayerSchedule: PrayerSchedule = PrayerTimesCalculator.calculateForToday(
        CitiesCatalog.byId("makkah"),
        use24Hour = true,
        language = AppLanguage.ARABIC
    ),
    val installedApps: List<InstalledAppRecord> = emptyList(),
    val favoriteCards: List<LauncherCardItem> = emptyList(),
    val mediaCards: List<LauncherCardItem> = emptyList(),
    val isSettingsDrawerOpen: Boolean = false,
    val activeAzkarDeck: AzkarDeckType? = null,
    val azkarIndex: Int = 0,
    val azkarCount: Int = 0,
    val isAllAppsOpen: Boolean = false,
    val isAmbientClockOpen: Boolean = false,
    val statusMessage: String? = null,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val appsRepo = InstalledAppsRepository(application)
    private val networkMonitor = NetworkMonitor(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        observeNetwork()
        loadInstalledApps()
        startClockTicker()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val strings = StringsRepository.forLanguage(prefs.language)
                val now = System.currentTimeMillis()
                val city = CitiesCatalog.byId(prefs.selectedCityId)
                val snapshot = DateTimeHelper.snapshot(prefs.language, prefs.use24HourClock, now)
                val prayer = PrayerTimesCalculator.calculateForToday(
                    city = city,
                    use24Hour = prefs.use24HourClock,
                    language = prefs.language,
                    nowMillis = now
                )

                _uiState.update { current ->
                    current.copy(
                        preferences = prefs,
                        strings = strings,
                        dateTime = snapshot,
                        prayerSchedule = prayer,
                        favoriteCards = appsRepo.buildFavoriteRow(
                            current.installedApps,
                            prefs.pinnedPackages,
                            strings
                        ),
                        mediaCards = appsRepo.buildMediaRow(
                            current.installedApps,
                            prefs.pinnedPackages,
                            strings
                        )
                    )
                }
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkMonitor.observeNetworkTransport().collect { transport ->
                _uiState.update { it.copy(networkTransport = transport) }
            }
        }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                appsRepo.loadInstalledApps()
            }
            _uiState.update { current ->
                current.copy(
                    installedApps = loaded,
                    favoriteCards = appsRepo.buildFavoriteRow(
                        loaded,
                        current.preferences.pinnedPackages,
                        current.strings
                    ),
                    mediaCards = appsRepo.buildMediaRow(
                        loaded,
                        current.preferences.pinnedPackages,
                        current.strings
                    )
                )
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                val prefs = _uiState.value.preferences
                val now = System.currentTimeMillis()
                val city = CitiesCatalog.byId(prefs.selectedCityId)
                val snapshot = DateTimeHelper.snapshot(prefs.language, prefs.use24HourClock, now)
                val prayer = PrayerTimesCalculator.calculateForToday(
                    city = city,
                    use24Hour = prefs.use24HourClock,
                    language = prefs.language,
                    nowMillis = now
                )
                _uiState.update {
                    it.copy(dateTime = snapshot, prayerSchedule = prayer)
                }
                delay(15_000L)
            }
        }
    }

    fun handleAction(action: LauncherAction) {
        when (action) {
            is LauncherAction.LaunchPackage -> {
                val ok = appsRepo.launchPackage(action.packageName)
                if (!ok) {
                    showTransientMessage(_uiState.value.strings.launchErrorMessage)
                }
            }

            LauncherAction.OpenWifiSettings -> {
                appsRepo.openSystemAction(Settings.ACTION_WIFI_SETTINGS)
            }

            LauncherAction.OpenSystemSettings -> {
                appsRepo.openSystemAction(Settings.ACTION_SETTINGS)
            }

            LauncherAction.OpenDisplaySettings -> {
                appsRepo.openSystemAction(Settings.ACTION_DISPLAY_SETTINGS)
            }

            LauncherAction.OpenAllApps -> {
                _uiState.update { it.copy(isAllAppsOpen = true) }
            }

            LauncherAction.OpenAmbientClock -> {
                _uiState.update { it.copy(isAmbientClockOpen = true) }
            }

            is LauncherAction.OpenAzkar -> {
                _uiState.update {
                    it.copy(
                        activeAzkarDeck = action.deckType,
                        azkarIndex = 0,
                        azkarCount = 0
                    )
                }
            }
        }
    }

    fun openSettingsDrawer() {
        _uiState.update { it.copy(isSettingsDrawerOpen = true) }
    }

    fun closeSettingsDrawer() {
        _uiState.update { it.copy(isSettingsDrawerOpen = false) }
    }

    fun closeAllApps() {
        _uiState.update { it.copy(isAllAppsOpen = false) }
    }

    fun closeAmbientClock() {
        _uiState.update { it.copy(isAmbientClockOpen = false) }
    }

    fun closeAzkarModal() {
        _uiState.update { it.copy(activeAzkarDeck = null, azkarIndex = 0, azkarCount = 0) }
    }

    fun incrementAzkarCount() {
        val deck = _uiState.value.activeAzkarDeck ?: return
        val items = AzkarCatalog.itemsFor(deck)
        val currentIdx = _uiState.value.azkarIndex.coerceIn(0, items.lastIndex)
        val target = items[currentIdx].targetCount
        val nextCount = (_uiState.value.azkarCount + 1).coerceAtMost(target)
        _uiState.update { it.copy(azkarCount = nextCount) }
    }

    fun resetAzkarCount() {
        _uiState.update { it.copy(azkarCount = 0) }
    }

    fun stepAzkarItem(delta: Int) {
        val deck = _uiState.value.activeAzkarDeck ?: return
        val items = AzkarCatalog.itemsFor(deck)
        if (items.isEmpty()) return
        val nextIndex = (_uiState.value.azkarIndex + delta + items.size) % items.size
        _uiState.update { it.copy(azkarIndex = nextIndex, azkarCount = 0) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setWallpaper(wallpaperId: String) {
        viewModelScope.launch { prefsRepo.setWallpaper(wallpaperId) }
    }

    fun setCardThemeStyle(style: CardThemeStyle) {
        viewModelScope.launch { prefsRepo.setCardThemeStyle(style) }
    }

    fun setVignetteLevel(level: VignetteLevel) {
        viewModelScope.launch { prefsRepo.setVignetteLevel(level) }
    }

    fun setUse24HourClock(use24Hour: Boolean) {
        viewModelScope.launch { prefsRepo.setUse24HourClock(use24Hour) }
    }

    fun setSalatModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSalatModeEnabled(enabled)
            if (!enabled) {
                _uiState.update { it.copy(activeAzkarDeck = null, azkarIndex = 0, azkarCount = 0) }
            }
        }
    }

    fun setCity(cityId: String) {
        viewModelScope.launch { prefsRepo.setCity(cityId) }
    }

    fun toggleRowVisibility(rowType: LauncherRowType) {
        viewModelScope.launch { prefsRepo.toggleRowVisibility(rowType) }
    }

    fun moveRow(rowType: LauncherRowType, moveUp: Boolean) {
        viewModelScope.launch { prefsRepo.moveRow(rowType, moveUp) }
    }

    fun togglePinnedPackage(packageName: String) {
        viewModelScope.launch { prefsRepo.togglePinnedPackage(packageName) }
    }

    private fun showTransientMessage(msg: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(statusMessage = msg) }
            delay(2500L)
            _uiState.update { it.copy(statusMessage = null) }
        }
    }
}
