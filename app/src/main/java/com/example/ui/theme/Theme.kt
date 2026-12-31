package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusFitLightColorScheme = lightColorScheme(
  primary = DeepGreenPrimary,
  onPrimary = CampusSurface,
  primaryContainer = LimeAccent,
  onPrimaryContainer = DeepGreenInk,
  secondary = LimeStrong,
  onSecondary = CampusSurface,
  secondaryContainer = CampusSurfaceLimeTint,
  onSecondaryContainer = DeepGreenInk,
  tertiary = WaterAccent,
  onTertiary = CampusSurface,
  tertiaryContainer = CampusSurfaceWaterTint,
  onTertiaryContainer = DeepGreenInk,
  background = CampusBackground,
  onBackground = DeepGreenInk,
  surface = CampusSurface,
  onSurface = DeepGreenInk,
  surfaceVariant = CampusSurfaceSubtle,
  onSurfaceVariant = DeepGreenMuted,
  outline = HairlineBorder,
  outlineVariant = LimeTrack,
  error = DangerRed,
  onError = CampusSurface,
  errorContainer = DangerContainer,
  onErrorContainer = DangerRed,
)

private val CampusFitShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampusFitTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CampusFitLightColorScheme,
    typography = CampusFitTypography,
    shapes = CampusFitShapes,
    content = content,
  )
}
