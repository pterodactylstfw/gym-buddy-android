package com.pterodactylstfw.gymbuddy.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// EMBER: paleta GymBuddy (negru cald + portocaliu -> coral)
val Ember = Color(0xFFFF6B35)
val EmberDeep = Color(0xFFE8551F) // accent pe fundal deschis, contrast mai bun
val Coral = Color(0xFFFF3D6E)
val Gold = Color(0xFFFFC23D)

// DARK (experienta principala)
val DarkBackground = Color(0xFF120D0B)
val DarkSurface = Color(0xFF1E1613)
val DarkSurfaceHigh = Color(0xFF2A1F1B)
val DarkTextPrimary = Color(0xFFFAF1EC)
val DarkTextSecondary = Color(0xFFA89890)
val DarkDivider = Color(0xFF3A2C26)

// LIGHT
val LightBackground = Color(0xFFFBF6F3)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceHigh = Color(0xFFF3EAE5)
val LightTextPrimary = Color(0xFF1A1210)
val LightTextSecondary = Color(0xFF7A6A62)
val LightDivider = Color(0xFFE6D9D2)

// SEMANTICE
val SuccessGreen = Color(0xFF3DD68C)
val WarningOrange = Gold
val InfoBlue = Color(0xFF5AA9FF)

// gradient mai temperat: portocaliu cald -> caramiziu, fara roz neon
val EmberSoftStart = Color(0xFFE8794F)
val EmberSoftEnd = Color(0xFFC4584A)
val EmberGradient = Brush.linearGradient(listOf(EmberSoftStart, EmberSoftEnd))
