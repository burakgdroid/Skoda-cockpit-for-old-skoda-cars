package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AmbientAccent

private val CockpitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RapidCockpitTheme(
    darkTheme: Boolean = true,
    accent: AmbientAccent = AmbientAccent.EMERALD,
    content: @Composable () -> Unit
) {
    val (darkPrimary, darkSecondary, darkContainer, lightPrimary) = when (accent) {
        AmbientAccent.EMERALD -> Quad(EmeraldPrimary, EmeraldSecondary, EmeraldContainer, EmeraldDarkPrimary)
        AmbientAccent.ICE_BLUE -> Quad(IceBluePrimary, IceBlueSecondary, IceBlueContainer, IceBlueDarkPrimary)
        AmbientAccent.AMBER -> Quad(AmberPrimary, AmberSecondary, AmberContainer, AmberDarkPrimary)
        AmbientAccent.SPORT_RED -> Quad(SportRedPrimary, SportRedSecondary, SportRedContainer, SportRedDarkPrimary)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = darkPrimary,
            onPrimary = Color(0xFF06110B),
            primaryContainer = darkContainer,
            onPrimaryContainer = darkSecondary,
            secondary = darkSecondary,
            onSecondary = Color(0xFF08120D),
            secondaryContainer = ObsidianSurfaceHighest,
            onSecondaryContainer = ObsidianTextPrimary,
            tertiary = StatusWarningAmber,
            onTertiary = Color(0xFF231500),
            background = ObsidianBg,
            onBackground = ObsidianTextPrimary,
            surface = ObsidianSurface,
            onSurface = ObsidianTextPrimary,
            surfaceVariant = ObsidianSurfaceHigh,
            onSurfaceVariant = ObsidianTextSecondary,
            surfaceContainerLowest = ObsidianBg,
            surfaceContainerLow = ObsidianSurface,
            surfaceContainer = ObsidianSurfaceHigh,
            surfaceContainerHigh = ObsidianSurfaceHighest,
            surfaceContainerHighest = Color(0xFF26322D),
            outline = ObsidianOutline,
            outlineVariant = Color(0xFF1D2723),
            error = StatusDangerRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = lightPrimary.copy(alpha = 0.14f),
            onPrimaryContainer = lightPrimary,
            secondary = lightPrimary,
            onSecondary = Color.White,
            secondaryContainer = DaylightSurfaceHighest,
            onSecondaryContainer = DaylightTextPrimary,
            tertiary = AmberDarkPrimary,
            onTertiary = Color.White,
            background = DaylightBg,
            onBackground = DaylightTextPrimary,
            surface = DaylightSurface,
            onSurface = DaylightTextPrimary,
            surfaceVariant = DaylightSurfaceHigh,
            onSurfaceVariant = DaylightTextSecondary,
            surfaceContainerLowest = DaylightBg,
            surfaceContainerLow = DaylightSurface,
            surfaceContainer = DaylightSurfaceHigh,
            surfaceContainerHigh = DaylightSurfaceHighest,
            surfaceContainerHighest = Color(0xFFCAD6D0),
            outline = DaylightOutline,
            outlineVariant = Color(0xFFD5DFD9),
            error = Color(0xFFC62828),
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = CockpitShapes,
        content = content
    )
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
