package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AvTimer
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CockpitUiState
import com.example.ui.components.MetricCard
import com.example.ui.components.SpeedHistoryChart
import com.example.ui.theme.StatusWarningAmber
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TripScreen(
    uiState: CockpitUiState,
    onGpsToggle: () -> Unit,
    onDemoToggle: () -> Unit,
    onResetTrip: () -> Unit,
    onSpeedLimitChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val tel = uiState.telemetry
    val mult = prefs.speedUnit.multiplierFromKmh
    val durationText = formatDuration(tel.tripDurationSeconds)
    val displayLimit = (prefs.speedLimitKmh * mult).roundToInt()

    // Two-column 16:9 landscape layout
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left: Live Speed Chart + GPS/Demo Controls + Limit Slider
        Column(
            modifier = Modifier
                .weight(0.52f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Yol Bilgisayarı",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "MaxiDOT Trip A • ${tel.gpsStatus.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (tel.isDemoMode) StatusWarningAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onResetTrip,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("trip_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Sıfırla", style = MaterialTheme.typography.labelLarge)
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CANLI HIZ GRAFİĞİ",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Limit: $displayLimit ${prefs.speedUnit.symbol}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusWarningAmber
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    ) {
                        SpeedHistoryChart(
                            speedHistoryKmh = tel.speedHistoryKmh,
                            speedUnit = prefs.speedUnit,
                            speedLimitKmh = prefs.speedLimitKmh
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onGpsToggle,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("trip_gps_button")
                ) {
                    Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (tel.isTracking && !tel.isDemoMode) "GPS Durdur" else "Canlı GPS",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FilledTonalButton(
                    onClick = onDemoToggle,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (tel.isDemoMode) StatusWarningAmber.copy(alpha = 0.24f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (tel.isDemoMode) StatusWarningAmber
                        else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("trip_demo_button")
                ) {
                    Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (tel.isDemoMode) "Demo Açık" else "Demo Test",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = StatusWarningAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Hız Uyarı Limiti",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "$displayLimit ${prefs.speedUnit.symbol}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = StatusWarningAmber
                        )
                    }
                    Slider(
                        value = prefs.speedLimitKmh.toFloat(),
                        onValueChange = { onSpeedLimitChange(it.roundToInt()) },
                        valueRange = 50f..200f,
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = StatusWarningAmber,
                            activeTrackColor = StatusWarningAmber
                        ),
                        modifier = Modifier.testTag("speed_limit_slider")
                    )
                }
            }
        }

        // Right: 2x3 Telemetry Grid + Coordinates
        Column(
            modifier = Modifier
                .weight(0.48f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "Anlık Hız",
                    value = (tel.speedKmh * mult).roundToInt().toString(),
                    unit = prefs.speedUnit.symbol,
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Ortalama Hız",
                    value = (tel.averageSpeedKmh * mult).roundToInt().toString(),
                    unit = prefs.speedUnit.symbol,
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "Maksimum Hız",
                    value = (tel.maxSpeedKmh * mult).roundToInt().toString(),
                    unit = prefs.speedUnit.symbol,
                    icon = Icons.Rounded.Warning,
                    accentColor = StatusWarningAmber,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Mesafe (Trip A)",
                    value = String.format(Locale.US, "%.2f", tel.tripDistanceKm),
                    unit = "km",
                    icon = Icons.Rounded.Straighten,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "Sürüş Süresi",
                    value = durationText,
                    icon = Icons.Rounded.AvTimer,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Rakım / Yön",
                    value = "${tel.altitudeMeters} m",
                    unit = tel.compassDirection,
                    icon = Icons.Rounded.Height,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (tel.latitude != null) Icons.Rounded.LocationOn else Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (tel.isDemoMode) "Konum (Simülasyon — İstanbul)" else "GPS Koordinatları",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val coords = if (tel.latitude != null && tel.longitude != null) {
                            String.format(
                                Locale.US,
                                "%.5f° K, %.5f° D  •  ±%.0f m",
                                tel.latitude,
                                tel.longitude,
                                tel.accuracyMeters ?: 0f
                            )
                        } else {
                            "Konum verisi bekleniyor..."
                        }
                        Text(
                            text = coords,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
