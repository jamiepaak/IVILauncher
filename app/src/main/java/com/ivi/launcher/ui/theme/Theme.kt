package com.ivi.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * IVI 런처 전용 테마
 * - 항상 다크 베이스 + 야간 모드 옵션 제공
 */

// 야간 모드 on/off 상태를 Compose 트리에 전파
val LocalNightMode = staticCompositionLocalOf { false }

private val DefaultDarkScheme = darkColorScheme(
    primary = IVIColors.Blue,
    onPrimary = IVIColors.TextPrimary,
    primaryContainer = IVIColors.BlueDark,
    onPrimaryContainer = IVIColors.TextPrimary,
    secondary = IVIColors.BlueLight,
    background = IVIColors.Black,
    onBackground = IVIColors.TextPrimary,
    surface = IVIColors.Surface,
    onSurface = IVIColors.TextPrimary,
    surfaceVariant = IVIColors.SurfaceVariant,
    onSurfaceVariant = IVIColors.TextSecondary,
    error = IVIColors.Error
)

private val NightModeScheme = darkColorScheme(
    primary = IVIColors.NightAmber,
    onPrimary = IVIColors.Black,
    primaryContainer = IVIColors.NightAmberDim,
    onPrimaryContainer = IVIColors.TextPrimary,
    secondary = IVIColors.NightAmber,
    background = IVIColors.Black,
    onBackground = IVIColors.NightAmber,
    surface = IVIColors.Surface,
    onSurface = IVIColors.NightAmber,
    surfaceVariant = IVIColors.SurfaceVariant,
    onSurfaceVariant = IVIColors.NightAmberDim,
    error = IVIColors.Error
)

@Composable
fun IVITheme(
    nightMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (nightMode) NightModeScheme else DefaultDarkScheme
    CompositionLocalProvider(LocalNightMode provides nightMode) {
        MaterialTheme(
            colorScheme = scheme,
            typography = IVITypography,
            content = content
        )
    }
}
