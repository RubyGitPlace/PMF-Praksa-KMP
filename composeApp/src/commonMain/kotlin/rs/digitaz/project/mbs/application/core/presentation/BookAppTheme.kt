package rs.digitaz.project.mbs.application.core.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BookAppColors.primary,
    onPrimary = BookAppColors.onPrimary,
    primaryContainer = BookAppColors.primaryContainer,
    onPrimaryContainer = BookAppColors.onPrimaryContainer,
    secondary = BookAppColors.secondary,
    onSecondary = BookAppColors.onSecondary,
    secondaryContainer = BookAppColors.secondaryContainer,
    onSecondaryContainer = BookAppColors.onSecondaryContainer,
    tertiary = BookAppColors.tertiary,
    onTertiary = BookAppColors.onTertiary,
    tertiaryContainer = BookAppColors.tertiaryContainer,
    onTertiaryContainer = BookAppColors.onTertiaryContainer,
    error = BookAppColors.error,
    onError = BookAppColors.onError,
    errorContainer = BookAppColors.errorContainer,
    onErrorContainer = BookAppColors.onErrorContainer,
    background = Color(0xFF121212),
    onBackground = Color(0xFFE1E1E1),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE1E1E1),
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = BookAppColors.outline,
    outlineVariant = Color(0xFF444444),
    scrim = BookAppColors.scrim,
    inverseSurface = BookAppColors.inverseSurface,
    inverseOnSurface = BookAppColors.inverseOnSurface,
    inversePrimary = BookAppColors.inversePrimary
)

private val LightColorScheme = lightColorScheme(
    primary = BookAppColors.primary,
    onPrimary = BookAppColors.onPrimary,
    primaryContainer = BookAppColors.primaryContainer,
    onPrimaryContainer = BookAppColors.onPrimaryContainer,
    secondary = BookAppColors.secondary,
    onSecondary = BookAppColors.onSecondary,
    secondaryContainer = BookAppColors.secondaryContainer,
    onSecondaryContainer = BookAppColors.onSecondaryContainer,
    tertiary = BookAppColors.tertiary,
    onTertiary = BookAppColors.onTertiary,
    tertiaryContainer = BookAppColors.tertiaryContainer,
    onTertiaryContainer = BookAppColors.onTertiaryContainer,
    error = BookAppColors.error,
    onError = BookAppColors.onError,
    errorContainer = BookAppColors.errorContainer,
    onErrorContainer = BookAppColors.onErrorContainer,
    background = BookAppColors.background,
    onBackground = BookAppColors.onBackground,
    surface = BookAppColors.surface,
    onSurface = BookAppColors.onSurface,
    surfaceVariant = BookAppColors.surfaceVariant,
    onSurfaceVariant = BookAppColors.onSurfaceVariant,
    outline = BookAppColors.outline,
    outlineVariant = BookAppColors.outlineVariant,
    scrim = BookAppColors.scrim,
    inverseSurface = BookAppColors.inverseSurface,
    inverseOnSurface = BookAppColors.inverseOnSurface,
    inversePrimary = BookAppColors.inversePrimary
)

@Composable
fun BookAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
