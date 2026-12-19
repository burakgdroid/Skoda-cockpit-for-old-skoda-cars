package com.example.viewmodel

import android.app.Application
import android.location.Location
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceControlHelper
import com.example.data.GpsTelemetryManager
import com.example.data.PreferencesRepository
import com.example.model.AmbientAccent
import com.example.model.CockpitTab
import com.example.model.CockpitUiState
import com.example.model.DeviceStatus
import com.example.model.GpsStatus
import com.example.model.MaintenanceItem
import com.example.model.MediaState
import com.example.model.RapidEngine
import com.example.model.RapidTrim
import com.example.model.SpeedUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sin

class CockpitViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PreferencesRepository(application)
    private val deviceHelper = DeviceControlHelper(application)

    private val gpsManager = GpsTelemetryManager(
        context = application,
        onLocationUpdate = { location -> handleRealLocation(location) },
        onStatusChanged = { status ->
            _uiState.update { state ->
                if (state.telemetry.isDemoMode) state
                else state.copy(telemetry = state.telemetry.copy(gpsStatus = status))
            }
        }
    )

    private val _uiState = MutableStateFlow(
        CockpitUiState(
            preferences = repository.loadPreferences(),
            maintenanceItems = repository.loadMaintenanceItems(),
            media = MediaState(
                isPlaying = deviceHelper.isMusicActive(),
                volume = deviceHelper.getMediaVolume(),
                maxVolume = deviceHelper.getMaxMediaVolume(),
                isMuted = deviceHelper.getMediaVolume() == 0
            )
        )
    )
    val uiState: StateFlow<CockpitUiState> = _uiState.asStateFlow()

    private var lastRealLocation: Location? = null
    private var previousVolumeBeforeMute: Int = 8
    private var demoJob: Job? = null
    private var tripTimerJob: Job? = null
    private var speedSumKmh = 0.0
    private var speedSamplesCount = 0

    private val turkishLocale = Locale("tr", "TR")
    private val timeFormat = SimpleDateFormat("HH:mm", turkishLocale)
    private val secondsFormat = SimpleDateFormat("ss", turkishLocale)
    private val dateFormat = SimpleDateFormat("d MMMM EEEE", turkishLocale)

    init {
        startClockAndDeviceMonitor()
        syncInitialGpsPermissionState()
    }

    private fun startClockAndDeviceMonitor() {
        viewModelScope.launch {
            while (isActive) {
                val now = Date()
                val (batteryPct, charging) = deviceHelper.readBatteryStatus()
                val currentVol = deviceHelper.getMediaVolume()
                val maxVol = deviceHelper.getMaxMediaVolume()
                val activeMusic = deviceHelper.isMusicActive()

                _uiState.update { state ->
                    state.copy(
                        device = DeviceStatus(
                            timeText = timeFormat.format(now),
                            secondsText = secondsFormat.format(now),
                            dateText = dateFormat.format(now),
                            batteryPercent = batteryPct,
                            isCharging = charging
                        ),
                        media = state.media.copy(
                            volume = currentVol,
                            maxVolume = maxVol,
                            isMuted = currentVol == 0,
                            isPlaying = if (activeMusic) true else state.media.isPlaying
                        )
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun syncInitialGpsPermissionState() {
        if (gpsManager.hasLocationPermission()) {
            _uiState.update {
                it.copy(telemetry = it.telemetry.copy(gpsStatus = GpsStatus.IDLE))
            }
        } else {
            _uiState.update {
                it.copy(telemetry = it.telemetry.copy(gpsStatus = GpsStatus.NO_PERMISSION))
            }
        }
    }

    fun selectTab(tab: CockpitTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun hasLocationPermission(): Boolean = gpsManager.hasLocationPermission()

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            startRealGps()
        } else {
            _uiState.update {
                it.copy(
                    telemetry = it.telemetry.copy(
                        gpsStatus = GpsStatus.NO_PERMISSION,
                        isTracking = false
                    ),
                    statusBannerMessage = "Canlı hız ölçümü için konum izni gerekli. Dilerseniz Demo Modunu açabilirsiniz."
                )
            }
        }
    }

    fun toggleGpsTracking() {
        val current = _uiState.value.telemetry
        if (current.isDemoMode) {
            stopDemoMode()
            startRealGps()
            return
        }
        if (current.isTracking) {
            stopRealGps()
        } else {
            startRealGps()
        }
    }

    private fun startRealGps() {
        stopDemoMode()
        val started = gpsManager.startTracking()
        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(isTracking = started),
                statusBannerMessage = if (started) "Canlı GPS hız takibi başlatıldı." else null
            )
        }
        if (started) {
            startTripTimer()
        }
    }

    private fun stopRealGps() {
        gpsManager.stopTracking()
        tripTimerJob?.cancel()
        tripTimerJob = null
        lastRealLocation = null
        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(
                    isTracking = false,
                    speedKmh = 0f,
                    gpsStatus = if (gpsManager.hasLocationPermission()) GpsStatus.IDLE else GpsStatus.NO_PERMISSION
                )
            )
        }
    }

    private fun handleRealLocation(location: Location) {
        if (_uiState.value.telemetry.isDemoMode) return

        val rawSpeedKmh = if (location.hasSpeed()) {
            (location.speed * 3.6f).coerceAtLeast(0f)
        } else {
            lastRealLocation?.let { prev ->
                val dtSec = ((location.time - prev.time) / 1000.0).coerceAtLeast(0.5)
                val distM = prev.distanceTo(location)
                if (distM > 1.5f) ((distM / dtSec) * 3.6).toFloat() else 0f
            } ?: 0f
        }

        // Ignore small stationary GPS jitter below 2.5 km/h
        val cleanSpeed = if (rawSpeedKmh < 2.5f) 0f else rawSpeedKmh

        var addedDistanceKm = 0.0
        lastRealLocation?.let { prev ->
            val meters = prev.distanceTo(location)
            if (meters in 3f..500f && location.accuracy <= 35f) {
                addedDistanceKm = meters / 1000.0
            }
        }
        lastRealLocation = location

        if (cleanSpeed > 1f) {
            speedSumKmh += cleanSpeed
            speedSamplesCount += 1
        }

        _uiState.update { state ->
            val t = state.telemetry
            val avg = if (speedSamplesCount > 0) (speedSumKmh / speedSamplesCount).toFloat() else t.averageSpeedKmh
            val newHistory = (t.speedHistoryKmh + cleanSpeed).takeLast(36)
            state.copy(
                telemetry = t.copy(
                    gpsStatus = GpsStatus.ACTIVE,
                    speedKmh = cleanSpeed,
                    averageSpeedKmh = avg,
                    maxSpeedKmh = maxOf(t.maxSpeedKmh, cleanSpeed),
                    tripDistanceKm = t.tripDistanceKm + addedDistanceKm,
                    altitudeMeters = if (location.hasAltitude()) location.altitude.toInt() else t.altitudeMeters,
                    headingDegrees = if (location.hasBearing()) location.bearing else t.headingDegrees,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                    speedHistoryKmh = newHistory
                )
            )
        }
    }

    fun toggleDemoMode() {
        if (_uiState.value.telemetry.isDemoMode) {
            stopDemoMode()
        } else {
            startDemoMode()
        }
    }

    private fun startDemoMode() {
        gpsManager.stopTracking()
        lastRealLocation = null
        demoJob?.cancel()
        speedSumKmh = 0.0
        speedSamplesCount = 0

        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(
                    isDemoMode = true,
                    isTracking = true,
                    gpsStatus = GpsStatus.ACTIVE,
                    tripDistanceKm = 0.0,
                    tripDurationSeconds = 0L,
                    maxSpeedKmh = 0f,
                    averageSpeedKmh = 0f,
                    speedHistoryKmh = emptyList()
                ),
                statusBannerMessage = "Güvenli Demo Modu aktif — göstergeler simülasyon verisi gösterir."
            )
        }
        startTripTimer()

        demoJob = viewModelScope.launch {
            var tick = 0
            while (isActive) {
                val wave = (sin(tick * 0.14) * 34.0) + (sin(tick * 0.045) * 28.0) + 74.0
                val simulatedSpeed = wave.toFloat().coerceIn(0f, 148f)
                val (gear, rpm) = estimateGearAndRpm(simulatedSpeed)
                val simulatedHeading = ((42f + tick * 1.4f) % 360f)
                val simulatedAlt = 118 + (sin(tick * 0.06) * 24).toInt()

                speedSumKmh += simulatedSpeed
                speedSamplesCount += 1

                _uiState.update { state ->
                    val t = state.telemetry
                    val addedKm = simulatedSpeed / 3600.0 * 0.65
                    val avg = (speedSumKmh / speedSamplesCount).toFloat()
                    state.copy(
                        telemetry = t.copy(
                            speedKmh = simulatedSpeed,
                            averageSpeedKmh = avg,
                            maxSpeedKmh = maxOf(t.maxSpeedKmh, simulatedSpeed),
                            tripDistanceKm = t.tripDistanceKm + addedKm,
                            altitudeMeters = simulatedAlt,
                            headingDegrees = simulatedHeading,
                            simulatedGear = gear,
                            simulatedRpm = rpm,
                            speedHistoryKmh = (t.speedHistoryKmh + simulatedSpeed).takeLast(36),
                            latitude = 41.0082,
                            longitude = 28.9784,
                            accuracyMeters = 3.0f
                        )
                    )
                }
                tick += 1
                delay(650L)
            }
        }
    }

    private fun stopDemoMode() {
        demoJob?.cancel()
        demoJob = null
        tripTimerJob?.cancel()
        tripTimerJob = null
        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(
                    isDemoMode = false,
                    isTracking = false,
                    speedKmh = 0f,
                    simulatedGear = "N",
                    simulatedRpm = 850,
                    gpsStatus = if (gpsManager.hasLocationPermission()) GpsStatus.IDLE else GpsStatus.NO_PERMISSION
                )
            )
        }
    }

    private fun estimateGearAndRpm(speedKmh: Float): Pair<String, Int> {
        return when {
            speedKmh < 5f -> "N" to 850
            speedKmh < 24f -> "1" to (1200 + (speedKmh * 90).toInt()).coerceAtMost(3600)
            speedKmh < 46f -> "2" to (1500 + ((speedKmh - 20f) * 70).toInt()).coerceAtMost(3500)
            speedKmh < 70f -> "3" to (1600 + ((speedKmh - 42f) * 58).toInt()).coerceAtMost(3400)
            speedKmh < 96f -> "4" to (1700 + ((speedKmh - 66f) * 50).toInt()).coerceAtMost(3300)
            else -> "5" to (1900 + ((speedKmh - 92f) * 32).toInt()).coerceAtMost(4200)
        }
    }

    private fun startTripTimer() {
        tripTimerJob?.cancel()
        tripTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.telemetry.isTracking) state
                    else state.copy(
                        telemetry = state.telemetry.copy(
                            tripDurationSeconds = state.telemetry.tripDurationSeconds + 1L
                        )
                    )
                }
            }
        }
    }

    fun resetTripComputer() {
        speedSumKmh = 0.0
        speedSamplesCount = 0
        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(
                    averageSpeedKmh = 0f,
                    maxSpeedKmh = 0f,
                    tripDistanceKm = 0.0,
                    tripDurationSeconds = 0L,
                    speedHistoryKmh = emptyList()
                ),
                statusBannerMessage = "Yol bilgisayarı (Trip A) sıfırlandı."
            )
        }
    }

    // Media Controls
    fun togglePlayPause() {
        deviceHelper.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update { state ->
            val nextPlaying = !state.media.isPlaying
            state.copy(
                media = state.media.copy(
                    isPlaying = nextPlaying,
                    lastCommandLabel = if (nextPlaying) "Oynat komutu gönderildi" else "Duraklat komutu gönderildi"
                )
            )
        }
    }

    fun skipNext() {
        deviceHelper.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        _uiState.update { state ->
            state.copy(
                media = state.media.copy(
                    isPlaying = true,
                    lastCommandLabel = "Sonraki parça"
                )
            )
        }
    }

    fun skipPrevious() {
        deviceHelper.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        _uiState.update { state ->
            state.copy(
                media = state.media.copy(
                    isPlaying = true,
                    lastCommandLabel = "Önceki parça"
                )
            )
        }
    }

    fun setVolume(value: Int) {
        deviceHelper.setMediaVolume(value)
        if (value > 0) previousVolumeBeforeMute = value
        _uiState.update { state ->
            state.copy(
                media = state.media.copy(
                    volume = value.coerceIn(0, state.media.maxVolume),
                    isMuted = value == 0
                )
            )
        }
    }

    fun toggleMute() {
        val current = _uiState.value.media
        if (current.isMuted) {
            setVolume(previousVolumeBeforeMute.coerceAtLeast(4))
        } else {
            previousVolumeBeforeMute = current.volume.coerceAtLeast(4)
            setVolume(0)
        }
    }

    fun selectSoundPreset(preset: String) {
        _uiState.update { state ->
            state.copy(media = state.media.copy(selectedPreset = preset))
        }
    }

    // Safe Intents
    fun launchAndroidAuto() {
        if (!deviceHelper.openAndroidAuto()) {
            val openedStore = deviceHelper.openAndroidAutoStorePage()
            if (openedStore) {
                showBanner("Android Auto kurulu değil — Google Play sayfası açılıyor.")
            } else {
                showBanner("Bu cihazda Android Auto bulunamadı. Lütfen araç ünitesine Android Auto kurun.")
            }
        }
    }

    fun launchNavigation() {
        if (!deviceHelper.openNavigation()) {
            showBanner("Cihazda uygun harita uygulaması bulunamadı.")
        }
    }

    fun launchDialer() {
        if (!deviceHelper.openDialer()) {
            showBanner("Telefon uygulaması açılamadı.")
        }
    }

    fun launchMusicApp() {
        if (!deviceHelper.openMusicApp()) {
            showBanner("Varsayılan müzik uygulaması bulunamadı.")
        }
    }

    fun launchVoiceCommand() {
        if (!deviceHelper.openVoiceCommand()) {
            showBanner("Sesli asistan uygulaması bulunamadı.")
        }
    }

    fun launchRadioUrl(name: String, url: String) {
        if (!deviceHelper.openWebUrl(url)) {
            showBanner("$name yayını açılamadı.")
        } else {
            showBanner("$name tarayıcıda açılıyor...")
        }
    }

    // Preferences & Vehicle Profile
    private fun updatePreferences(transform: (com.example.model.CockpitPreferences) -> com.example.model.CockpitPreferences) {
        val updated = transform(_uiState.value.preferences)
        repository.savePreferences(updated)
        _uiState.update { it.copy(preferences = updated) }
    }

    fun selectAccent(accent: AmbientAccent) = updatePreferences { it.copy(ambientAccent = accent) }
    fun setDarkTheme(dark: Boolean) = updatePreferences { it.copy(darkTheme = dark) }
    fun selectEngine(engine: RapidEngine) = updatePreferences { it.copy(selectedEngine = engine) }
    fun selectTrim(trim: RapidTrim) = updatePreferences { it.copy(selectedTrim = trim) }
    fun updateOdometer(km: Int) = updatePreferences { it.copy(odometerKm = km.coerceIn(0, 999999)) }
    fun selectSpeedUnit(unit: SpeedUnit) = updatePreferences { it.copy(speedUnit = unit) }
    fun setSpeedLimit(kmh: Int) = updatePreferences { it.copy(speedLimitKmh = kmh.coerceIn(50, 200)) }
    fun setKeepScreenOn(enabled: Boolean) = updatePreferences { it.copy(keepScreenOn = enabled) }
    fun toggleNightDimOverlay() = updatePreferences { it.copy(dimNightOverlay = !it.dimNightOverlay) }

    // Maintenance CRUD
    fun toggleMaintenanceCompleted(id: String) {
        val updated = _uiState.value.maintenanceItems.map { item ->
            if (item.id == id) item.copy(completed = !item.completed) else item
        }
        repository.saveMaintenanceItems(updated)
        _uiState.update { it.copy(maintenanceItems = updated) }
    }

    fun addMaintenanceItem(title: String, category: String, nextDueKm: Int, note: String) {
        if (title.isBlank()) return
        val newItem = MaintenanceItem(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            category = category.trim().ifBlank { "Periyodik" },
            nextDueKm = nextDueKm.coerceAtLeast(100),
            note = note.trim()
        )
        val updated = listOf(newItem) + _uiState.value.maintenanceItems
        repository.saveMaintenanceItems(updated)
        _uiState.update {
            it.copy(
                maintenanceItems = updated,
                statusBannerMessage = "\"${newItem.title}\" bakım listesine eklendi."
            )
        }
    }

    fun deleteMaintenanceItem(id: String) {
        val updated = _uiState.value.maintenanceItems.filterNot { it.id == id }
        repository.saveMaintenanceItems(updated)
        _uiState.update { it.copy(maintenanceItems = updated) }
    }

    fun clearBannerMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    override fun onCleared() {
        super.onCleared()
        demoJob?.cancel()
        tripTimerJob?.cancel()
        gpsManager.stopTracking()
    }
}
