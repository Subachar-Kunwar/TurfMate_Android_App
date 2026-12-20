package com.example.turfmate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = PitchGreen, onPrimary = Color.White,
    primaryContainer = GreenSoft, onPrimaryContainer = PitchDeep,
    background = Surface, onBackground = OnSurface,
    surface = Surface, onSurface = OnSurface,
    surfaceContainerHighest = Color.White, outlineVariant = Outline
)

@Composable
fun TurfMateTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, typography = Typography, content = content)