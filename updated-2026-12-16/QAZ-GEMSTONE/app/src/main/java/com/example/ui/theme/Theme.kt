package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QazColorScheme = darkColorScheme(
    primary = QazCyan,
    onPrimary = QazBackground,
    secondary = QazMagenta,
    onSecondary = QazBackground,
    tertiary = QazViolet,
    onTertiary = QazBackground,
    background = QazBackground,
    onBackground = QazText,
    surface = QazSurfaceSolid,
    onSurface = QazText,
    surfaceVariant = QazSurfaceElevated,
    onSurfaceVariant = QazMuted,
    outline = QazBorder,
    error = QazCoral,
    onError = QazBackground,
)

private val QazShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun QazGemstoneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QazColorScheme,
        typography = Typography,
        shapes = QazShapes,
        content = content,
    )
}
