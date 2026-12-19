package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CockpitTab
import com.example.model.CockpitUiState
import com.example.ui.components.SpeedometerGauge
import com.example.ui.theme.StatusWarningAmber
import java.util.Locale

@Composable
fun CockpitHomeScreen(
    uiState: CockpitUiState,
    onGpsToggle: () -> Unit,
    onDemoToggle: () -> Unit,
    onOpenTab: (CockpitTab) -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onLaunchNavigation: () -> Unit,
    onLaunchDialer: () -> Unit,
    onLaunchMusic: () -> Unit,
    onLaunchVoice: () -> Unit,
    onPrevTrack: () -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val tel = uiState.telemetry
    val media = uiState.media

    // Purpose-built zero-scroll 16:9 Android car head-unit split cockpit
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Column (38%): Live Radial Speedometer + GPS/Demo buttons
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .weight(0.39f)
                .fillMaxHeight()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    SpeedometerGauge(
                        speedKmh = tel.speedKmh,
                        speedUnit = prefs.speedUnit,
                        speedLimitKmh = prefs.speedLimitKmh,
                        compassDirection = tel.compassDirection,
                        headingDegrees = tel.headingDegrees,
                        isDemoMode = tel.isDemoMode,
                        simulatedGear = tel.simulatedGear,
                        simulatedRpm = tel.simulatedRpm
                    )
                }

                // Compact Trip A Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniStatBadge(
                        label = "TRIP A",
                        value = "${String.format(Locale.US, "%.1f", tel.tripDistanceKm)} km"
                    )
                    MiniStatBadge(
                        label = "ORT.",
                        value = "${(tel.averageSpeedKmh * prefs.speedUnit.multiplierFromKmh).toInt()} ${prefs.speedUnit.symbol}"
                    )
                    MiniStatBadge(
                        label = "MAKS.",
                        value = "${(tel.maxSpeedKmh * prefs.speedUnit.multiplierFromKmh).toInt()} ${prefs.speedUnit.symbol}"
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onGpsToggle,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tel.isTracking && !tel.isDemoMode) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = if (tel.isTracking && !tel.isDemoMode) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gps_toggle_button")
                    ) {
                        Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (tel.isTracking && !tel.isDemoMode) "Durdur" else "GPS",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    FilledTonalButton(
                        onClick = onDemoToggle,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (tel.isDemoMode) StatusWarningAmber.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = if (tel.isDemoMode) StatusWarningAmber
                            else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("demo_toggle_button")
                    ) {
                        Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (tel.isDemoMode) "Kapat" else "Demo",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Right Column (61%): Red 2017 Spaceback Hero + Direct Android Auto Banner + Quick Dock + Mini Media
        Column(
            modifier = Modifier
                .weight(0.61f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Red 2017 Skoda Rapid Spaceback Studio Hero Card
            RapidSpacebackHeroCard(
                uiState = uiState,
                onClick = { onOpenTab(CockpitTab.VEHICLE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.35f)
            )

            // Prominent Direct Android Auto Button Card
            AndroidAutoBannerButton(
                onClick = onLaunchAndroidAuto,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.62f)
            )

            // 4-Column Head-Unit Quick Launch Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.68f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactHeadUnitTile(
                    icon = Icons.Rounded.Navigation,
                    label = "Harita",
                    onClick = onLaunchNavigation,
                    testTag = "quick_nav_button",
                    modifier = Modifier.weight(1f)
                )
                CompactHeadUnitTile(
                    icon = Icons.Rounded.Call,
                    label = "Telefon",
                    onClick = onLaunchDialer,
                    testTag = "quick_phone_button",
                    modifier = Modifier.weight(1f)
                )
                CompactHeadUnitTile(
                    icon = Icons.Rounded.MusicNote,
                    label = "Müzik",
                    onClick = onLaunchMusic,
                    testTag = "quick_music_button",
                    modifier = Modifier.weight(1f)
                )
                CompactHeadUnitTile(
                    icon = Icons.Rounded.Mic,
                    label = "Sesli",
                    onClick = onLaunchVoice,
                    testTag = "quick_voice_button",
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom Mini Media Control Deck
            MiniMediaBar(
                isPlaying = media.isPlaying,
                isMuted = media.isMuted,
                volume = media.volume,
                maxVolume = media.maxVolume,
                statusLabel = media.lastCommandLabel,
                onPrev = onPrevTrack,
                onPlayPause = onPlayPause,
                onNext = onNextTrack,
                onToggleMute = onToggleMute,
                onOpenMedia = { onOpenTab(CockpitTab.MEDIA) }
            )
        }
    }
}

@Composable
private fun MiniStatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun RapidSpacebackHeroCard(
    uiState: CockpitUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val primary = MaterialTheme.colorScheme.primary
    val odometerFormatted = String.format(Locale("tr", "TR"), "%,d", prefs.odometerKm)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF0A0C0B))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("rapid_hero_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_rapid_hero),
            contentDescription = "Kırmızı 2017 Skoda Rapid Spaceback",
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            modifier = Modifier.fillMaxSize()
        )
        // Left-side subtle readability scrim while leaving red Spaceback crystal clear on right
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xF0070909),
                            0.42f to Color(0xA6070909),
                            0.70f to Color(0x14070909),
                            1.0f to Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(primary, CircleShape)
                )
                Text(
                    text = "NH1 SPACEBACK • ${prefs.selectedTrim.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = primary
                )
            }

            Column {
                Text(
                    text = "2017 Škoda Rapid",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Spaceback • Kırmızı",
                    style = MaterialTheme.typography.titleMedium,
                    color = primary,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${prefs.selectedEngine.displayName}  •  $odometerFormatted km",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD5DDD9),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AndroidAutoBannerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.28f),
                        Color(0xFF1A2822)
                    )
                )
            )
            .border(1.5.dp, primary.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
            .testTag("home_android_auto_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(primary, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = "Android Auto",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Android Auto",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "Tek dokunuşla doğrudan başlat",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(primary.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Aç",
                    tint = primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactHeadUnitTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxHeight()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniMediaBar(
    isPlaying: Boolean,
    isMuted: Boolean,
    volume: Int,
    maxVolume: Int,
    statusLabel: String,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenMedia: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenMedia)
            .testTag("mini_media_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_media_cover),
                contentDescription = "Medya kapağı",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Medya",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = "$statusLabel • ${(volume * 100 / maxVolume.coerceAtLeast(1))}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onPrev, modifier = Modifier.testTag("mini_prev_button")) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Önceki parça", modifier = Modifier.size(24.dp))
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .testTag("mini_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Duraklat" else "Oynat",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.testTag("mini_next_button")) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Sonraki parça", modifier = Modifier.size(24.dp))
            }
            IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mini_mute_button")) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeMute else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "Sesi aç" else "Sessize al",
                    tint = if (isMuted) StatusWarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
