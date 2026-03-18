package com.aakhalid.nfal.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── Material 3 colour schemes ────────────────────────────────────────────────

private val CitrusDreamColorScheme = lightColorScheme(
    primary            = CitrusLight.Primary,
    onPrimary          = CitrusLight.OnPrimary,
    primaryContainer   = CitrusLight.PrimaryContainer,
    onPrimaryContainer = CitrusLight.OnPrimaryContainer,
    secondary          = CitrusLight.Secondary,
    onSecondary        = CitrusLight.OnSecondary,
    secondaryContainer = CitrusLight.SecondaryContainer,
    onSecondaryContainer = CitrusLight.OnSecondaryContainer,
    tertiary           = CitrusLight.Tertiary,
    onTertiary         = CitrusLight.OnTertiary,
    tertiaryContainer  = CitrusLight.TertiaryContainer,
    onTertiaryContainer= CitrusLight.OnTertiaryContainer,
    background         = CitrusLight.Background,
    onBackground       = CitrusLight.OnBackground,
    surface            = CitrusLight.Surface,
    onSurface          = CitrusLight.OnSurface,
    surfaceVariant     = CitrusLight.SurfaceVariant,
    onSurfaceVariant   = CitrusLight.OnSurfaceVariant,
    outline            = CitrusLight.Outline,
    outlineVariant     = CitrusLight.OutlineVariant,
    error              = CitrusLight.Error,
    onError            = CitrusLight.OnError,
)

private val VoidEleganceColorScheme = darkColorScheme(
    primary            = VoidDark.Primary,
    onPrimary          = VoidDark.OnPrimary,
    primaryContainer   = VoidDark.PrimaryContainer,
    onPrimaryContainer = VoidDark.OnPrimaryContainer,
    secondary          = VoidDark.Secondary,
    onSecondary        = VoidDark.OnSecondary,
    secondaryContainer = VoidDark.SecondaryContainer,
    onSecondaryContainer = VoidDark.OnSecondaryContainer,
    tertiary           = VoidDark.Tertiary,
    onTertiary         = VoidDark.OnTertiary,
    tertiaryContainer  = VoidDark.TertiaryContainer,
    onTertiaryContainer= VoidDark.OnTertiaryContainer,
    background         = VoidDark.Background,
    onBackground       = VoidDark.OnBackground,
    surface            = VoidDark.Surface,
    onSurface          = VoidDark.OnSurface,
    surfaceVariant     = VoidDark.SurfaceVariant,
    onSurfaceVariant   = VoidDark.OnSurfaceVariant,
    outline            = VoidDark.Outline,
    outlineVariant     = VoidDark.OutlineVariant,
    error              = VoidDark.Error,
    onError            = VoidDark.OnError,
)

// ─── Extra colours (glow, FAB shadow) exposed via CompositionLocal ────────────

data class NfalExtraColors(
    val accentGlow: Color,
    val cardBorder: Color,
    val fabShadow:  Color,
    val offlineBg:  Color,
    val offlineText:Color,
)

val LocalNfalColors = staticCompositionLocalOf {
    NfalExtraColors(
        accentGlow  = VoidDark.AccentGlow,
        cardBorder  = VoidDark.CardBorder,
        fabShadow   = VoidDark.FabShadow,
        offlineBg   = VoidDark.OfflineBg,
        offlineText = VoidDark.OfflineText,
    )
}

// ─── Theme composable ─────────────────────────────────────────────────────────

@Composable
fun NfalTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) VoidEleganceColorScheme else CitrusDreamColorScheme
    val extraColors = if (darkTheme) {
        NfalExtraColors(
            accentGlow  = VoidDark.AccentGlow,
            cardBorder  = VoidDark.CardBorder,
            fabShadow   = VoidDark.FabShadow,
            offlineBg   = VoidDark.OfflineBg,
            offlineText = VoidDark.OfflineText,
        )
    } else {
        NfalExtraColors(
            accentGlow  = CitrusLight.AccentGlow,
            cardBorder  = CitrusLight.CardBorder,
            fabShadow   = CitrusLight.FabShadow,
            offlineBg   = CitrusLight.OfflineBg,
            offlineText = CitrusLight.OfflineText,
        )
    }

    // Apply status and navigation bar colours
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor       = Color.Transparent.toArgb()
            window.navigationBarColor   = Color.Transparent.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars     = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalNfalColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = AppTypography,
            content     = content,
        )
    }
}
