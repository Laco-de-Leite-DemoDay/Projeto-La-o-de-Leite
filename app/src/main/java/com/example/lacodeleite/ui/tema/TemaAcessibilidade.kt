package com.example.lacodeleite

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

// Cores e preferencias visuais que valem para o app inteiro.
internal val DarkPurple = Color(0xFF4B006E)
internal val DeepPurple = Color(0xFF5D36A8)
internal val Purple = Color(0xFF7B4DCC)
internal val Lilac = Color(0xFFB58CF0)
internal val LilacLight = Color(0xFFEDE3FF)
internal val SoftBg = Color(0xFFF8F3FF)
internal val Success = Color(0xFF3B8A62)
internal val Danger = Color(0xFFD15353)

internal val Bg = SoftBg
internal val BgLight = Color(0xFFFFFAFF)
internal val PurpleSoft = LilacLight
internal val PurpleDark = DarkPurple
internal val PurpleMid = DeepPurple
internal val White = Color.White

internal val LocalAccessibilityPrefs = staticCompositionLocalOf { AccessibilityPrefs() }
internal val LocalGuidedSpeaker = staticCompositionLocalOf<(String) -> Unit> { {} }

@Composable
fun AccessibilityAppTheme(prefs: AccessibilityPrefs, content: @Composable () -> Unit) {
    val baseDensity = LocalDensity.current
    val fontScale = if (prefs.largeText) 1.10f else 1f

    CompositionLocalProvider(
        LocalAccessibilityPrefs provides prefs,
        LocalDensity provides Density(baseDensity.density, baseDensity.fontScale * fontScale)
    ) {
        MaterialTheme(content = content)
    }
}

@Composable
internal fun accessibleDark() = if (LocalAccessibilityPrefs.current.highContrast) Color.Black else PurpleDark

@Composable
internal fun accessibleMid() = if (LocalAccessibilityPrefs.current.highContrast) Color(0xFF260044) else PurpleMid

@Composable
internal fun accessiblePurple() = if (LocalAccessibilityPrefs.current.highContrast) Color(0xFF3D0070) else Purple

@Composable
internal fun accessibleSoft() = if (LocalAccessibilityPrefs.current.highContrast) Color.White else PurpleSoft
