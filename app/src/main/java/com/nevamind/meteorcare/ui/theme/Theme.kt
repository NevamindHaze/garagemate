package com.nevamind.meteorcare.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Royal Enfield warm bronze/amber, with soft pastel tiles by day and deep jewel tones by night.

private val BronzeLight = Color(0xFF8C5A2B)
private val AmberDark = Color(0xFFE0A85B)

private val LightColors = lightColorScheme(
    primary = BronzeLight,
    onPrimary = Color.White,
    secondary = Color(0xFF4E6E64),
    background = Color(0xFFFFFBF5),
    onBackground = Color(0xFF1F1B16),
    surface = Color.White,
    onSurface = Color(0xFF1F1B16),
    surfaceVariant = Color(0xFFF2EADF),
    onSurfaceVariant = Color(0xFF5A5247),
)

private val DarkColors = darkColorScheme(
    primary = AmberDark,
    onPrimary = Color(0xFF221804),
    secondary = Color(0xFF8FC7B5),
    background = Color(0xFF121018),
    onBackground = Color(0xFFEDE6DD),
    surface = Color(0xFF1E1B26),
    onSurface = Color(0xFFEDE6DD),
    surfaceVariant = Color(0xFF2A2633),
    onSurfaceVariant = Color(0xFFCBC2D1),
)

/** Status colours for the service verdict, tuned per theme. */
data class StatusColors(val ok: Color, val soon: Color, val overdue: Color)

/** Soft tile backgrounds used across the home screen. */
data class TileColors(val a: Color, val b: Color, val c: Color, val d: Color)

object AppColors {
    val lightStatus = StatusColors(Color(0xFF2E7D4F), Color(0xFFB8860B), Color(0xFFB3261E))
    val darkStatus = StatusColors(Color(0xFF6BD199), Color(0xFFE6B450), Color(0xFFF2887E))

    val lightTiles = TileColors(Color(0xFFE8F5E9), Color(0xFFFFF0E6), Color(0xFFEDE7F6), Color(0xFFE3F2FD))
    val darkTiles = TileColors(Color(0xFF15362B), Color(0xFF3A2A1E), Color(0xFF2A1E3A), Color(0xFF10303A))
}

@Composable
fun MeteorCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}

@Composable
fun statusColors(): StatusColors =
    if (isSystemInDarkTheme()) AppColors.darkStatus else AppColors.lightStatus

@Composable
fun tileColors(): TileColors =
    if (isSystemInDarkTheme()) AppColors.darkTiles else AppColors.lightTiles
