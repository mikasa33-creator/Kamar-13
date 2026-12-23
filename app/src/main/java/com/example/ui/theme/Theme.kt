package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Kamar13ColorScheme = darkColorScheme(
    primary = LanternAmber,
    onPrimary = ObsidianBg,
    primaryContainer = PanelElevated,
    onPrimaryContainer = JasmineCream,
    secondary = BloodCrimson,
    onSecondary = JasmineCream,
    tertiary = GhostCyan,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = JasmineCream,
    surface = PlumSlate,
    onSurface = JasmineCream,
    surfaceVariant = PanelElevated,
    onSurfaceVariant = AgedAsh,
    outline = BrassSoft,
)

private val Kamar13Shapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
)

@Composable
fun Kamar13Theme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = Kamar13ColorScheme,
        typography = AppTypography,
        shapes = Kamar13Shapes,
        content = content,
    )
}
