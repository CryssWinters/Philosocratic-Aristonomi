package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = AmberGold,
  onPrimary = OnAmberGold,
  primaryContainer = BasaltSurface,
  onPrimaryContainer = AmberGold,
  secondary = EmpiricalCyan,
  onSecondary = OnEmpiricalCyan,
  secondaryContainer = SmokedObsidian,
  onSecondaryContainer = EmpiricalCyan,
  tertiary = AetherViolet,
  onTertiary = OnAetherViolet,
  background = ObsidianVoid,
  onBackground = AlabasterWhite,
  surface = BasaltSurface,
  onSurface = AlabasterWhite,
  surfaceVariant = SmokedObsidian,
  onSurfaceVariant = MutedSlate,
  outline = DimSlate,
  outlineVariant = OutlineBorder
)

@Immutable
data class ArchivalPalette(
  val isDark: Boolean,
  val paper: Color,
  val surface: Color,
  val surfaceAlt: Color,
  val ink: Color,
  val mutedInk: Color,
  val rule: Color,
  val accent: Color,
  val link: Color
)

val LightArchivalPalette = ArchivalPalette(
  isDark = false,
  paper = AlabasterPaper,
  surface = AlabasterSurface,
  surfaceAlt = AlabasterSurfaceAlt,
  ink = AlabasterInk,
  mutedInk = AlabasterMutedInk,
  rule = AlabasterRule,
  accent = AlabasterAccent,
  link = AlabasterLink
)

val DarkArchivalPalette = ArchivalPalette(
  isDark = true,
  paper = IronGallInk,
  surface = IronGallSurface,
  surfaceAlt = IronGallSurfaceAlt,
  ink = IronGallText,
  mutedInk = IronGallMutedText,
  rule = IronGallRule,
  accent = IronGallAccent,
  link = IronGallLink
)

private val ArchivalLightColorScheme = lightColorScheme(
  primary = AlabasterAccent,
  onPrimary = AlabasterPaper,
  primaryContainer = AlabasterSurface,
  onPrimaryContainer = AlabasterInk,
  secondary = AlabasterLink,
  onSecondary = AlabasterPaper,
  background = AlabasterPaper,
  onBackground = AlabasterInk,
  surface = AlabasterSurface,
  onSurface = AlabasterInk,
  surfaceVariant = AlabasterSurfaceAlt,
  onSurfaceVariant = AlabasterMutedInk,
  outline = AlabasterMutedInk,
  outlineVariant = AlabasterRule
)

private val ArchivalDarkColorScheme = darkColorScheme(
  primary = IronGallAccent,
  onPrimary = IronGallInk,
  primaryContainer = IronGallSurface,
  onPrimaryContainer = IronGallText,
  secondary = IronGallLink,
  onSecondary = IronGallInk,
  background = IronGallInk,
  onBackground = IronGallText,
  surface = IronGallSurface,
  onSurface = IronGallText,
  surfaceVariant = IronGallSurfaceAlt,
  onSurfaceVariant = IronGallMutedText,
  outline = IronGallMutedText,
  outlineVariant = IronGallRule
)

val LocalArchivalPalette = staticCompositionLocalOf { LightArchivalPalette }

@Composable
fun AffectWarrantTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = DarkColorScheme,
    typography = AffectWarrantTypography,
    content = content
  )
}

@Composable
fun ArchivalBroadsideTheme(
  darkPaper: Boolean,
  content: @Composable () -> Unit
) {
  val palette = if (darkPaper) DarkArchivalPalette else LightArchivalPalette
  val scheme = if (darkPaper) ArchivalDarkColorScheme else ArchivalLightColorScheme
  CompositionLocalProvider(LocalArchivalPalette provides palette) {
    MaterialTheme(
      colorScheme = scheme,
      typography = AffectWarrantTypography,
      content = content
    )
  }
}

