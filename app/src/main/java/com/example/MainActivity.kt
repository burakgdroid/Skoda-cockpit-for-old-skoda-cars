package com.example

import android.Manifest
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CockpitTab
import com.example.ui.components.CockpitTopBar
import com.example.ui.screens.CockpitHomeScreen
import com.example.ui.screens.MediaScreen
import com.example.ui.screens.TripScreen
import com.example.ui.screens.VehicleScreen
import com.example.ui.theme.RapidCockpitTheme
import com.example.viewmodel.CockpitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CockpitViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Keep head-unit screen awake during driving when enabled
            DisposableEffect(uiState.preferences.keepScreenOn) {
                if (uiState.preferences.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {}
            }

            RapidCockpitTheme(
                darkTheme = uiState.preferences.darkTheme,
                accent = uiState.preferences.ambientAccent
            ) {
                RapidCockpitApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun RapidCockpitApp(viewModel: CockpitViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val handleGpsToggle: () -> Unit = {
        if (viewModel.hasLocationPermission() || uiState.telemetry.isDemoMode) {
            viewModel.toggleGpsTracking()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBannerMessage()
        }
    }

    // Back press from secondary tabs returns to Cockpit home
    BackHandler(enabled = uiState.currentTab != CockpitTab.COCKPIT) {
        viewModel.selectTab(CockpitTab.COCKPIT)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            // Dedicated 16:9 Android Head-Unit Layout with persistent left NavigationRail
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .width(84.dp)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    header = {
                        // Direct 1-tap Android Auto quick button pinned on every screen
                        Column(
                            modifier = Modifier
                                .padding(top = 6.dp, bottom = 10.dp)
                                .size(width = 64.dp, height = 60.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { viewModel.launchAndroidAuto() }
                                .testTag("rail_android_auto_button"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = "Android Auto başlat",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "AUTO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CockpitTab.entries.forEach { tab ->
                            val selected = uiState.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                // Subtle vertical divider separating dock rail from head-unit canvas
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                )

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    CockpitTopBar(
                        device = uiState.device,
                        gpsStatus = uiState.telemetry.gpsStatus,
                        isDemoMode = uiState.telemetry.isDemoMode,
                        dimNightOverlay = uiState.preferences.dimNightOverlay,
                        onGpsClick = handleGpsToggle,
                        onToggleDim = { viewModel.toggleNightDimOverlay() }
                    )

                    Crossfade(
                        targetState = uiState.currentTab,
                        label = "cockpit_tab_transition",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            CockpitTab.COCKPIT -> CockpitHomeScreen(
                                uiState = uiState,
                                onGpsToggle = handleGpsToggle,
                                onDemoToggle = { viewModel.toggleDemoMode() },
                                onOpenTab = { viewModel.selectTab(it) },
                                onLaunchAndroidAuto = { viewModel.launchAndroidAuto() },
                                onLaunchNavigation = { viewModel.launchNavigation() },
                                onLaunchDialer = { viewModel.launchDialer() },
                                onLaunchMusic = { viewModel.launchMusicApp() },
                                onLaunchVoice = { viewModel.launchVoiceCommand() },
                                onPrevTrack = { viewModel.skipPrevious() },
                                onPlayPause = { viewModel.togglePlayPause() },
                                onNextTrack = { viewModel.skipNext() },
                                onToggleMute = { viewModel.toggleMute() }
                            )

                            CockpitTab.TRIP -> TripScreen(
                                uiState = uiState,
                                onGpsToggle = handleGpsToggle,
                                onDemoToggle = { viewModel.toggleDemoMode() },
                                onResetTrip = { viewModel.resetTripComputer() },
                                onSpeedLimitChange = { viewModel.setSpeedLimit(it) }
                            )

                            CockpitTab.MEDIA -> MediaScreen(
                                uiState = uiState,
                                onPrevTrack = { viewModel.skipPrevious() },
                                onPlayPause = { viewModel.togglePlayPause() },
                                onNextTrack = { viewModel.skipNext() },
                                onVolumeChange = { viewModel.setVolume(it) },
                                onToggleMute = { viewModel.toggleMute() },
                                onSelectPreset = { viewModel.selectSoundPreset(it) },
                                onLaunchMusicApp = { viewModel.launchMusicApp() },
                                onLaunchRadio = { name, url -> viewModel.launchRadioUrl(name, url) }
                            )

                            CockpitTab.VEHICLE -> VehicleScreen(
                                uiState = uiState,
                                onSelectEngine = { viewModel.selectEngine(it) },
                                onSelectTrim = { viewModel.selectTrim(it) },
                                onUpdateOdometer = { viewModel.updateOdometer(it) },
                                onSelectAccent = { viewModel.selectAccent(it) },
                                onSetDarkTheme = { viewModel.setDarkTheme(it) },
                                onSelectSpeedUnit = { viewModel.selectSpeedUnit(it) },
                                onSetKeepScreenOn = { viewModel.setKeepScreenOn(it) },
                                onDemoToggle = { viewModel.toggleDemoMode() },
                                onToggleMaintenanceDone = { viewModel.toggleMaintenanceCompleted(it) },
                                onAddMaintenance = { title, cat, km, note ->
                                    viewModel.addMaintenanceItem(title, cat, km, note)
                                },
                                onDeleteMaintenance = { viewModel.deleteMaintenanceItem(it) }
                            )
                        }
                    }
                }
            }
        }

        // Optional non-blocking night driving dimmer overlay
        if (uiState.preferences.dimNightOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
            )
        }
    }
}

private fun tabIcon(tab: CockpitTab, selected: Boolean): ImageVector {
    return when (tab) {
        CockpitTab.COCKPIT -> if (selected) Icons.Rounded.Speed else Icons.Outlined.Speed
        CockpitTab.TRIP -> if (selected) Icons.Rounded.Route else Icons.Outlined.Route
        CockpitTab.MEDIA -> if (selected) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote
        CockpitTab.VEHICLE -> if (selected) Icons.Rounded.DirectionsCar else Icons.Outlined.DirectionsCar
    }
}
