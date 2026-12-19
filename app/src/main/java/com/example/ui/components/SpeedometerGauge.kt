package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SpeedUnit
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusWarningAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SpeedometerGauge(
    speedKmh: Float,
    speedUnit: SpeedUnit,
    speedLimitKmh: Int,
    compassDirection: String,
    headingDegrees: Float,
    isDemoMode: Boolean,
    simulatedGear: String,
    simulatedRpm: Int,
    modifier: Modifier = Modifier
) {
    val maxGaugeValue = speedUnit.maxGauge.toFloat()
    val displaySpeed = speedKmh * speedUnit.multiplierFromKmh
    val displayLimit = speedLimitKmh * speedUnit.multiplierFromKmh
    val isOverLimit = speedKmh > speedLimitKmh && speedKmh > 5f

    val animatedSpeed by animateFloatAsState(
        targetValue = displaySpeed.coerceIn(0f, maxGaugeValue),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "speed_gauge"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val tickMutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val activeArcColor by animateColorAsState(
        targetValue = if (isOverLimit) StatusDangerRed else primaryColor,
        label = "arc_color"
    )

    val startAngle = 140f
    val totalSweep = 260f
    val speedFraction = (animatedSpeed / maxGaugeValue).coerceIn(0f, 1f)
    val limitFraction = (displayLimit / maxGaugeValue).coerceIn(0f, 1f)

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val strokePx = size.minDimension * 0.055f
            val inset = strokePx * 1.1f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f

            // Ambient radial glow behind cluster
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeArcColor.copy(alpha = if (isOverLimit) 0.24f else 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerRadius * 0.96f
                ),
                radius = outerRadius * 0.96f,
                center = center
            )

            // Inner subtle bezel ring
            drawCircle(
                color = surfaceColor.copy(alpha = 0.65f),
                radius = outerRadius * 0.78f,
                center = center
            )
            drawCircle(
                color = trackColor.copy(alpha = 0.35f),
                radius = outerRadius * 0.78f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Background dial arc track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Subtle speed limit zone arc (from limit to max)
            drawArc(
                color = StatusDangerRed.copy(alpha = 0.22f),
                startAngle = startAngle + totalSweep * limitFraction,
                sweepAngle = totalSweep * (1f - limitFraction),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx * 0.65f, cap = StrokeCap.Butt)
            )

            // Active glowing progress sweep
            if (speedFraction > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to primaryColor.copy(alpha = 0.75f),
                        0.5f to secondaryColor,
                        1.0f to activeArcColor
                    ),
                    startAngle = startAngle,
                    sweepAngle = totalSweep * speedFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Calibrated Škoda-style tick marks
            val majorCount = 11
            val totalTicks = (majorCount - 1) * 4
            for (i in 0..totalTicks) {
                val frac = i.toFloat() / totalTicks
                val angleDeg = startAngle + totalSweep * frac
                val angleRad = angleDeg * (PI / 180.0)
                val isMajor = i % 4 == 0
                val isPastSpeed = frac <= speedFraction

                val tickOuter = outerRadius * 0.80f
                val tickInner = if (isMajor) outerRadius * 0.70f else outerRadius * 0.745f

                val start = Offset(
                    x = center.x + (cos(angleRad) * tickInner).toFloat(),
                    y = center.y + (sin(angleRad) * tickInner).toFloat()
                )
                val end = Offset(
                    x = center.x + (cos(angleRad) * tickOuter).toFloat(),
                    y = center.y + (sin(angleRad) * tickOuter).toFloat()
                )

                val tickColor = when {
                    isPastSpeed && isOverLimit -> StatusDangerRed
                    isPastSpeed -> activeArcColor
                    isMajor -> onSurfaceColor.copy(alpha = 0.55f)
                    else -> tickMutedColor
                }

                drawLine(
                    color = tickColor,
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Limit marker notch
            val limitAngleRad = (startAngle + totalSweep * limitFraction) * (PI / 180.0)
            val limInner = outerRadius * 0.83f
            val limOuter = outerRadius * 0.96f
            drawLine(
                color = StatusWarningAmber,
                start = Offset(
                    x = center.x + (cos(limitAngleRad) * limInner).toFloat(),
                    y = center.y + (sin(limitAngleRad) * limInner).toFloat()
                ),
                end = Offset(
                    x = center.x + (cos(limitAngleRad) * limOuter).toFloat(),
                    y = center.y + (sin(limitAngleRad) * limOuter).toFloat()
                ),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Crisp pointer tip along outer arc
            val needleAngle = startAngle + totalSweep * speedFraction
            rotate(degrees = needleAngle, pivot = center) {
                drawLine(
                    color = activeArcColor,
                    start = Offset(center.x + outerRadius * 0.61f, center.y),
                    end = Offset(center.x + outerRadius * 0.88f, center.y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(center.x + outerRadius * 0.66f, center.y),
                    end = Offset(center.x + outerRadius * 0.86f, center.y),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Center tabular readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isOverLimit) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(StatusDangerRed.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                        .border(1.dp, StatusDangerRed.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Hız sınırı aşıldı",
                        tint = StatusDangerRed,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "LIMIT ${displayLimit.roundToInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusDangerRed
                    )
                }
                Spacer(Modifier.height(4.dp))
            }

            Text(
                text = animatedSpeed.roundToInt().toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 68.sp,
                    lineHeight = 70.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isOverLimit) StatusDangerRed else MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = speedUnit.symbol.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))

            // Compass badge or Demo Gear/RPM strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = "Pusula",
                        tint = primaryColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$compassDirection ${headingDegrees.roundToInt()}°",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (isDemoMode) {
                    Box(
                        modifier = Modifier
                            .background(primaryColor.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
                            .border(1.dp, primaryColor.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "V$simulatedGear • ${simulatedRpm} d/dk",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor
                        )
                    }
                }
            }
        }
    }
}
