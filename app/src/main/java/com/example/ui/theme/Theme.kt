package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NecroRigColorScheme = darkColorScheme(
  primary = RigAmber,
  onPrimary = VoidBlack,
  primaryContainer = RigAmberDim,
  onPrimaryContainer = RigAmberBright,
  secondary = StasisCyan,
  onSecondary = VoidBlack,
  secondaryContainer = StasisCyanDim,
  onSecondaryContainer = StasisCyan,
  tertiary = RigGreen,
  onTertiary = VoidBlack,
  background = VoidBlack,
  onBackground = BoneWhite,
  surface = SteelSurface,
  onSurface = BoneWhite,
  surfaceVariant = GunmetalCard,
  onSurfaceVariant = SteelMuted,
  surfaceContainerLowest = VoidBlack,
  surfaceContainerLow = BulkheadDark,
  surfaceContainer = SteelSurface,
  surfaceContainerHigh = GunmetalCard,
  surfaceContainerHighest = GunmetalHigh,
  outline = GrateBorder,
  outlineVariant = GunmetalHigh,
  error = NecroCrimson,
  onError = BoneWhite,
  errorContainer = NecroCrimsonDark,
  onErrorContainer = BoneWhite,
)

private val IndustrialShapes = Shapes(
  extraSmall = RoundedCornerShape(2.dp),
  small = RoundedCornerShape(3.dp),
  medium = RoundedCornerShape(4.dp),
  large = RoundedCornerShape(6.dp),
  extraLarge = RoundedCornerShape(8.dp),
)

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = NecroRigColorScheme,
    typography = Typography,
    shapes = IndustrialShapes,
    content = content,
  )
}
