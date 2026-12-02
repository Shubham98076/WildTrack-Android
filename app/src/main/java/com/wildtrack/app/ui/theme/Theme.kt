package com.wildtrack.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = Tint,
    onPrimaryContainer = Green900,
    secondary = Green900,
    secondaryContainer = Green100,
    onSecondaryContainer = Green900,
    tertiary = Amber,
    background = PageBg,
    onBackground = TextColor,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Tint,
    onSurfaceVariant = Muted,
    outline = ChipBorder,
    outlineVariant = Line,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF7FAF8),
    surfaceContainerHighest = Tint,
)

/**
 * The website's look. The app uses its light colours only for now, like the website, which has no
 * dark mode either.
 */
@Composable
fun WildTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = Typography) {
        // The page background of the website on a phone (ios.css): a soft green glow at the top
        // left, a blue one at the top right and a little sun at the bottom, on light grey-green
        Box(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFEEF5F1), Color(0xFFF2F5F8))))
                .drawBehind {
                    val u = density
                    drawRect(Brush.radialGradient(listOf(Color(0x3834C759), Color.Transparent), center = Offset.Zero, radius = 700f * u))
                    drawRect(Brush.radialGradient(listOf(Color(0x385AC8FA), Color.Transparent), center = Offset(size.width, 0f), radius = 650f * u))
                    drawRect(Brush.radialGradient(listOf(Color(0x29FFCC00), Color.Transparent), center = Offset(size.width * 0.6f, size.height * 1.1f), radius = 750f * u))
                },
        ) { content() }
    }
}
