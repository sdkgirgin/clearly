package com.clearly.cleaner.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val HeroGradient = Brush.linearGradient(listOf(Color(0xFF0B6B58), Color(0xFF1AA68A)))
val WarnColor = Color(0xFFC77D12)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0E7C66),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEFE5),
    onPrimaryContainer = Color(0xFF00382C),
    secondary = Color(0xFF3F6B8C),
    background = Color(0xFFF2F7F5),
    onBackground = Color(0xFF14201D),
    surface = Color.White,
    onSurface = Color(0xFF14201D),
    surfaceVariant = Color(0xFFE3ECE9),
    onSurfaceVariant = Color(0xFF50605B),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4FD6B4),
    onPrimary = Color(0xFF00382C),
    primaryContainer = Color(0xFF12453A),
    onPrimaryContainer = Color(0xFFBDF3E4),
    secondary = Color(0xFF8CBCE0),
    background = Color(0xFF0B1311),
    onBackground = Color(0xFFE2ECE8),
    surface = Color(0xFF141E1B),
    onSurface = Color(0xFFE2ECE8),
    surfaceVariant = Color(0xFF22302C),
    onSurfaceVariant = Color(0xFF9DB1AA),
    error = Color(0xFFFF8A80),
)

@Composable
fun ClearlyTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}
