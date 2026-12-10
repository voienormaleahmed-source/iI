package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val QamarTvDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = ObsidianSurface,
    primaryContainer = GlassTintFocused,
    onPrimaryContainer = PureWhite,
    secondary = LuminousCyan,
    onSecondary = ObsidianSurface,
    tertiary = WarmAmber,
    onTertiary = ObsidianSurface,
    background = ObsidianSurface,
    onBackground = SoftWhite,
    surface = ObsidianContainer,
    onSurface = SoftWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = MutedText,
    outline = GlassBorderSubtle,
    error = CoralAlert
)

@Composable
fun QamarTvTheme(
    useArabicFont: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = QamarTvDarkColorScheme,
        typography = launcherTypography(useArabicFont = useArabicFont),
        content = content
    )
}
