package com.newsfuse.shared.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.newsfuse.app.core.ui.theme.backgroundDark
import com.newsfuse.app.core.ui.theme.backgroundLight
import com.newsfuse.app.core.ui.theme.errorContainerDark
import com.newsfuse.app.core.ui.theme.errorContainerLight
import com.newsfuse.app.core.ui.theme.errorDark
import com.newsfuse.app.core.ui.theme.errorLight
import com.newsfuse.app.core.ui.theme.inverseOnSurfaceDark
import com.newsfuse.app.core.ui.theme.inverseOnSurfaceLight
import com.newsfuse.app.core.ui.theme.inversePrimaryDark
import com.newsfuse.app.core.ui.theme.inversePrimaryLight
import com.newsfuse.app.core.ui.theme.inverseSurfaceDark
import com.newsfuse.app.core.ui.theme.inverseSurfaceLight
import com.newsfuse.app.core.ui.theme.onBackgroundDark
import com.newsfuse.app.core.ui.theme.onBackgroundLight
import com.newsfuse.app.core.ui.theme.onErrorContainerDark
import com.newsfuse.app.core.ui.theme.onErrorContainerLight
import com.newsfuse.app.core.ui.theme.onErrorDark
import com.newsfuse.app.core.ui.theme.onErrorLight
import com.newsfuse.app.core.ui.theme.onPrimaryContainerDark
import com.newsfuse.app.core.ui.theme.onPrimaryContainerLight
import com.newsfuse.app.core.ui.theme.onPrimaryDark
import com.newsfuse.app.core.ui.theme.onPrimaryLight
import com.newsfuse.app.core.ui.theme.onSecondaryContainerDark
import com.newsfuse.app.core.ui.theme.onSecondaryContainerLight
import com.newsfuse.app.core.ui.theme.onSecondaryDark
import com.newsfuse.app.core.ui.theme.onSecondaryLight
import com.newsfuse.app.core.ui.theme.onSurfaceDark
import com.newsfuse.app.core.ui.theme.onSurfaceLight
import com.newsfuse.app.core.ui.theme.onSurfaceVariantDark
import com.newsfuse.app.core.ui.theme.onSurfaceVariantLight
import com.newsfuse.app.core.ui.theme.onTertiaryContainerDark
import com.newsfuse.app.core.ui.theme.onTertiaryContainerLight
import com.newsfuse.app.core.ui.theme.onTertiaryDark
import com.newsfuse.app.core.ui.theme.onTertiaryLight
import com.newsfuse.app.core.ui.theme.outlineDark
import com.newsfuse.app.core.ui.theme.outlineLight
import com.newsfuse.app.core.ui.theme.outlineVariantDark
import com.newsfuse.app.core.ui.theme.outlineVariantLight
import com.newsfuse.app.core.ui.theme.primaryContainerDark
import com.newsfuse.app.core.ui.theme.primaryContainerLight
import com.newsfuse.app.core.ui.theme.primaryDark
import com.newsfuse.app.core.ui.theme.primaryLight
import com.newsfuse.app.core.ui.theme.scrimDark
import com.newsfuse.app.core.ui.theme.scrimLight
import com.newsfuse.app.core.ui.theme.secondaryContainerDark
import com.newsfuse.app.core.ui.theme.secondaryContainerLight
import com.newsfuse.app.core.ui.theme.secondaryDark
import com.newsfuse.app.core.ui.theme.secondaryLight
import com.newsfuse.app.core.ui.theme.surfaceBrightDark
import com.newsfuse.app.core.ui.theme.surfaceBrightLight
import com.newsfuse.app.core.ui.theme.surfaceContainerDark
import com.newsfuse.app.core.ui.theme.surfaceContainerHighDark
import com.newsfuse.app.core.ui.theme.surfaceContainerHighLight
import com.newsfuse.app.core.ui.theme.surfaceContainerHighestDark
import com.newsfuse.app.core.ui.theme.surfaceContainerHighestLight
import com.newsfuse.app.core.ui.theme.surfaceContainerLight
import com.newsfuse.app.core.ui.theme.surfaceContainerLowDark
import com.newsfuse.app.core.ui.theme.surfaceContainerLowLight
import com.newsfuse.app.core.ui.theme.surfaceContainerLowestDark
import com.newsfuse.app.core.ui.theme.surfaceContainerLowestLight
import com.newsfuse.app.core.ui.theme.surfaceDark
import com.newsfuse.app.core.ui.theme.surfaceDimDark
import com.newsfuse.app.core.ui.theme.surfaceDimLight
import com.newsfuse.app.core.ui.theme.surfaceLight
import com.newsfuse.app.core.ui.theme.surfaceVariantDark
import com.newsfuse.app.core.ui.theme.surfaceVariantLight
import com.newsfuse.app.core.ui.theme.tertiaryContainerDark
import com.newsfuse.app.core.ui.theme.tertiaryContainerLight
import com.newsfuse.app.core.ui.theme.tertiaryDark
import com.newsfuse.app.core.ui.theme.tertiaryLight

private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

@Composable
fun NewsFuseThemeContent(
    darkTheme: Boolean = isSystemInDarkTheme(),
    typography: Typography = Typography(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkScheme else lightScheme,
        typography = typography,
        content = content,
    )
}
