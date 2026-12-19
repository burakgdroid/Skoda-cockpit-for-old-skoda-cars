package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.SpeedUnit
import com.example.ui.theme.StatusWarningAmber

@Composable
fun SpeedHistoryChart(
    speedHistoryKmh: List<Float>,
    speedUnit: SpeedUnit,
    speedLimitKmh: Int,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    if (speedHistoryKmh.size < 2) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Grafik için GPS başlatın veya Demo Modunu açın",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val converted = speedHistoryKmh.map { it * speedUnit.multiplierFromKmh }
    val limitConverted = speedLimitKmh * speedUnit.multiplierFromKmh
    val maxVal = maxOf(converted.maxOrNull() ?: 100f, limitConverted * 1.15f, 60f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padY = 12.dp.toPx()
        val usableH = (h - padY * 2f).coerceAtLeast(1f)

        // Subtle horizontal reference lines
        for (i in 0..3) {
            val y = padY + usableH * (i / 3f)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Speed limit dashed line
        val limitY = padY + usableH * (1f - (limitConverted / maxVal).coerceIn(0f, 1f))
        drawLine(
            color = StatusWarningAmber.copy(alpha = 0.7f),
            start = Offset(0f, limitY),
            end = Offset(w, limitY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )

        val stepX = w / (converted.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()

        converted.forEachIndexed { idx, value ->
            val x = idx * stepX
            val y = padY + usableH * (1f - (value / maxVal).coerceIn(0f, 1f))
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - padY)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (idx - 1) * stepX
                val prevY = padY + usableH * (1f - (converted[idx - 1] / maxVal).coerceIn(0f, 1f))
                val midX = (prevX + x) / 2f
                linePath.cubicTo(midX, prevY, midX, y, x, y)
                fillPath.cubicTo(midX, prevY, midX, y, x, y)
            }
        }

        fillPath.lineTo(w, h - padY)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent),
                startY = padY,
                endY = h
            )
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Last live dot
        val lastX = w
        val lastY = padY + usableH * (1f - (converted.last() / maxVal).coerceIn(0f, 1f))
        drawCircle(color = lineColor.copy(alpha = 0.25f), radius = 8.dp.toPx(), center = Offset(lastX, lastY))
        drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(lastX, lastY))
    }
}
