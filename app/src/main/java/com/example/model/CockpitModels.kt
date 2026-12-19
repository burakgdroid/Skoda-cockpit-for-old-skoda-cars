package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.SportRedPrimary

enum class CockpitTab(val label: String) {
    COCKPIT("Kokpit"),
    TRIP("Sürüş"),
    MEDIA("Medya"),
    VEHICLE("Araç")
}

enum class AmbientAccent(
    val displayName: String,
    val swatch: Color
) {
    EMERALD("Zümrüt Yeşili", EmeraldPrimary),
    ICE_BLUE("Buz Mavisi", IceBluePrimary),
    AMBER("Kehribar", AmberPrimary),
    SPORT_RED("Spor Kırmızı", SportRedPrimary)
}

enum class SpeedUnit(val symbol: String, val multiplierFromKmh: Float, val maxGauge: Int) {
    KMH("km/s", 1.0f, 220),
    MPH("mil/s", 0.621371f, 140)
}

enum class RapidEngine(
    val displayName: String,
    val horsepower: String,
    val fuelType: String,
    val torque: String,
    val consumption: String
) {
    TSI_10_95("1.0 TSI (95 HP)", "95 BG", "Benzin", "160 Nm", "4.5 L/100 km"),
    TSI_10_110("1.0 TSI (110 HP)", "110 BG", "Benzin", "200 Nm", "4.7 L/100 km"),
    TSI_12_90("1.2 TSI (90 HP)", "90 BG", "Benzin", "160 Nm", "4.7 L/100 km"),
    TSI_14_DSG("1.4 TSI DSG (125 HP)", "125 BG", "Benzin • DSG", "200 Nm", "4.8 L/100 km"),
    TDI_14_90("1.4 TDI (90 HP)", "90 BG", "Dizel", "230 Nm", "3.6 L/100 km"),
    TDI_16_115("1.6 TDI (115 HP)", "115 BG", "Dizel", "250 Nm", "4.1 L/100 km")
}

enum class RapidTrim(val displayName: String) {
    ACTIVE("Active"),
    AMBITION("Ambition"),
    STYLE("Style"),
    MONTE_CARLO("Monte Carlo")
}

enum class GpsStatus(val label: String) {
    IDLE("GPS Kapalı"),
    NO_PERMISSION("İzin Bekleniyor"),
    SEARCHING("Uydu Aranıyor"),
    ACTIVE("GPS Bağlı"),
    UNAVAILABLE("GPS Yok")
}

data class MaintenanceItem(
    val id: String,
    val title: String,
    val category: String,
    val nextDueKm: Int,
    val note: String = "",
    val completed: Boolean = false
)

data class TelemetryState(
    val gpsStatus: GpsStatus = GpsStatus.IDLE,
    val isTracking: Boolean = false,
    val isDemoMode: Boolean = false,
    val speedKmh: Float = 0f,
    val averageSpeedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val tripDistanceKm: Double = 0.0,
    val tripDurationSeconds: Long = 0L,
    val altitudeMeters: Int = 0,
    val headingDegrees: Float = 0f,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val speedHistoryKmh: List<Float> = emptyList(),
    val simulatedGear: String = "N",
    val simulatedRpm: Int = 850
) {
    val compassDirection: String
        get() {
            val normalized = ((headingDegrees % 360f) + 360f) % 360f
            return when {
                normalized < 22.5f || normalized >= 337.5f -> "K"
                normalized < 67.5f -> "KD"
                normalized < 112.5f -> "D"
                normalized < 157.5f -> "GD"
                normalized < 202.5f -> "G"
                normalized < 247.5f -> "GB"
                normalized < 292.5f -> "B"
                else -> "KB"
            }
        }
}

data class MediaState(
    val isPlaying: Boolean = false,
    val volume: Int = 8,
    val maxVolume: Int = 15,
    val isMuted: Boolean = false,
    val selectedPreset: String = "Dengeli",
    val lastCommandLabel: String = "Cihaz medyasına bağlı"
)

data class DeviceStatus(
    val timeText: String = "12:00",
    val secondsText: String = "00",
    val dateText: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false
)

data class CockpitPreferences(
    val vehicleNickname: String = "2017 Škoda Rapid Spaceback",
    val selectedEngine: RapidEngine = RapidEngine.TSI_10_95,
    val selectedTrim: RapidTrim = RapidTrim.MONTE_CARLO,
    val odometerKm: Int = 112450,
    val ambientAccent: AmbientAccent = AmbientAccent.SPORT_RED,
    val darkTheme: Boolean = true,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val speedLimitKmh: Int = 120,
    val keepScreenOn: Boolean = true,
    val dimNightOverlay: Boolean = false
)

data class RadioShortcut(
    val id: String,
    val name: String,
    val frequency: String,
    val genre: String,
    val streamWebUrl: String
)

data class CockpitUiState(
    val currentTab: CockpitTab = CockpitTab.COCKPIT,
    val preferences: CockpitPreferences = CockpitPreferences(),
    val telemetry: TelemetryState = TelemetryState(),
    val media: MediaState = MediaState(),
    val device: DeviceStatus = DeviceStatus(),
    val maintenanceItems: List<MaintenanceItem> = emptyList(),
    val statusBannerMessage: String? = null
)

val DefaultRadioShortcuts = listOf(
    RadioShortcut("trt_fm", "TRT FM", "91.4", "Pop / Ulusal", "https://radyo.trt.net.tr/"),
    RadioShortcut("joyturk", "JoyTurk", "89.0", "Türkçe Akustik", "https://karnaval.com/radyolar/joyturk"),
    RadioShortcut("power_fm", "Power FM", "100.0", "Yabancı Hit", "https://www.powerapp.com.tr/"),
    RadioShortcut("metro_fm", "Metro FM", "97.2", "Uluslararası", "https://karnaval.com/radyolar/metrofm"),
    RadioShortcut("fenomen", "Radyo Fenomen", "100.4", "Dans / Pop", "https://www.radyofenomen.com/")
)

fun defaultMaintenanceItems(): List<MaintenanceItem> = listOf(
    MaintenanceItem("oil", "Motor Yağı & Filtre Seti", "Periyodik", 120000, "5W-30 VW 504 00 / 507 00 onaylı"),
    MaintenanceItem("brake", "Ön / Arka Fren Balatası", "Güvenlik", 125000, "Disk kalınlığı kontrolü ile"),
    MaintenanceItem("timing", "Triger Seti & Devirdaim", "Ağır Bakım", 150000, "Her 5 yıl veya 90-120 bin km"),
    MaintenanceItem("tires", "Lastik Rotasyon & Balans", "Lastik", 118000, "Ön 2.2 / Arka 2.2 Bar (normal yük)"),
    MaintenanceItem("cabin", "Polen & Hava Filtresi", "Klima", 120000, "Aktif karbonlu polen filtresi"),
    MaintenanceItem("inspection", "TÜVTÜRK Muayene Hazırlık", "Resmi", 130000, "Far ayarı, silecek, ilk yardım çantası")
)
