package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VintageDarkColorScheme = darkColorScheme(
  primary = MaroonPrimaryLight,
  onPrimary = ParchmentLight,
  primaryContainer = MaroonPrimaryDark,
  onPrimaryContainer = ParchmentBase,
  secondary = ForestGreenLight,
  onSecondary = ParchmentLight,
  secondaryContainer = ForestGreenDark,
  onSecondaryContainer = ParchmentBase,
  tertiary = GoldLeaf,
  onTertiary = WoodEspresso,
  tertiaryContainer = AntiqueBrass,
  onTertiaryContainer = ParchmentLight,
  background = WoodEspresso,
  onBackground = ParchmentBase,
  surface = WoodDark,
  onSurface = ParchmentBase,
  surfaceVariant = WoodMedium,
  onSurfaceVariant = ParchmentDark,
  outline = WoodWarm,
  outlineVariant = WoodDark
)

private val VintageLightColorScheme = lightColorScheme(
  primary = MaroonPrimary,
  onPrimary = ParchmentLight,
  primaryContainer = Color(0xFFF3D2D6),
  onPrimaryContainer = MaroonPrimaryDark,
  secondary = ForestGreen,
  onSecondary = ParchmentLight,
  secondaryContainer = Color(0xFFD4E8DC),
  onSecondaryContainer = ForestGreenDark,
  tertiary = MustardYellow,
  onTertiary = InkBlack,
  tertiaryContainer = Color(0xFFFDF0D5),
  onTertiaryContainer = Color(0xFF4A3405),
  background = ParchmentLight,
  onBackground = InkBlack,
  surface = ParchmentBase,
  onSurface = InkBlack,
  surfaceVariant = ParchmentDark,
  onSurfaceVariant = InkMuted,
  outline = ParchmentBorder,
  outlineVariant = Color(0xFFE2D3B8)
)

@Composable
fun TPWorldTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) VintageDarkColorScheme else VintageLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
