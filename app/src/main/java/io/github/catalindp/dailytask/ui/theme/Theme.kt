package io.github.catalindp.dailytask.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoDeepText,

    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = SlateDeepText,

    tertiary = Butter,
    onTertiary = Color.White,
    tertiaryContainer = ButterContainer,
    onTertiaryContainer = ButterDeepText,

    background = IvoryBackground,
    onBackground = InkText,

    surface = IvoryBackground,
    onSurface = InkText,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = SurfaceLowestLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceHighLight,
    surfaceContainerHighest = SurfaceHighestLight,

    inverseSurface = Color(0xFF303036),
    inverseOnSurface = Color(0xFFF2F0F7),
    inversePrimary = IndigoLight,

    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,

    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = OnIndigoLight,
    primaryContainer = IndigoDarkContainer,
    onPrimaryContainer = IndigoContainer,

    secondary = SlateLight,
    onSecondary = SlateDeepText,
    secondaryContainer = SlateDarkContainer,
    onSecondaryContainer = SlateContainer,

    tertiary = ButterLight,
    onTertiary = ButterDeepText,
    tertiaryContainer = ButterDarkContainer,
    onTertiaryContainer = ButterContainer,

    background = NightBackground,
    onBackground = NightText,

    surface = NightBackground,
    onSurface = NightText,
    surfaceVariant = SurfaceHighDark,
    onSurfaceVariant = NightMutedText,
    surfaceContainerLowest = SurfaceLowestDark,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = SurfaceHighestDark,

    inverseSurface = NightText,
    inverseOnSurface = Color(0xFF303036),
    inversePrimary = Indigo,

    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,

    error = ErrorLight,
    onError = Color(0xFF690005),
    errorContainer = ErrorDarkContainer,
    onErrorContainer = ErrorContainer
)

@Composable
fun DailyTaskManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // No dynamic colour on purpose: the app always uses its own palette.
    // System bar colours and icon contrast are handled by enableEdgeToEdge() in MainActivity.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}