package com.example.moviediary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// LIGHT MODE - yellow background, black buttons, white cards (like the Planner wireframe)
private val LightColors = lightColorScheme(
    primary = CinemaBlack,                 // buttons, switches, links
    onPrimary = PopcornYellow,             // text on buttons
    primaryContainer = CinemaBlack,        // poster placeholder
    onPrimaryContainer = PopcornYellow,
    secondary = CinemaBlack,
    onSecondary = PopcornYellow,
    secondaryContainer = PopcornYellow,    // selected tab in the bottom bar
    onSecondaryContainer = CinemaBlack,
    background = PopcornYellow,            // screen background
    onBackground = CinemaBlack,
    surface = PopcornYellow,               // top app bar, outlined cards
    onSurface = CinemaBlack,
    surfaceVariant = PureWhite,
    onSurfaceVariant = InkGrey,            // hints, labels, unselected icons
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,       // elevated cards
    surfaceContainer = PureWhite,          // bottom bar / navigation rail
    surfaceContainerHigh = PureWhite,      // dialogs, date picker
    surfaceContainerHighest = PureWhite,   // list cards
    outline = CinemaBlack,                 // outlined buttons, text fields
    outlineVariant = InkGrey,
    error = ErrorRed,
    onError = PureWhite
)

// DARK MODE - black background, yellow buttons, white text (like the Home/Diary wireframes)
private val DarkColors = darkColorScheme(
    primary = PopcornYellow,
    onPrimary = CinemaBlack,
    primaryContainer = PopcornYellow,      // poster placeholder
    onPrimaryContainer = CinemaBlack,
    secondary = PopcornYellow,
    onSecondary = CinemaBlack,
    secondaryContainer = PopcornYellow,    // selected tab in the bottom bar
    onSecondaryContainer = CinemaBlack,
    background = CinemaBlack,
    onBackground = PureWhite,
    surface = CinemaBlack,
    onSurface = PureWhite,
    surfaceVariant = ScreenGrey,
    onSurfaceVariant = SoftGrey,
    surfaceContainerLowest = CinemaBlack,
    surfaceContainerLow = ScreenGrey,
    surfaceContainer = ScreenGrey,
    surfaceContainerHigh = ScreenGreyLight,
    surfaceContainerHighest = ScreenGreyLight,
    outline = PopcornYellow,
    outlineVariant = SoftGrey,
    error = ErrorRedLight,
    onError = CinemaBlack
)

/**
 * The app theme. Every Material 3 component reads its colours from here,
 * so changing these two schemes recolours the whole app.
 */
@Composable
fun MovieDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}