package com.pterodactylstfw.gymbuddy.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pterodactylstfw.gymbuddy.R

// Space Grotesk pentru titluri si cifre mari, Inter pentru text
val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
    Font(R.font.space_grotesk_bold, FontWeight.ExtraBold),
    Font(R.font.space_grotesk_bold, FontWeight.Black)
)

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_bold, FontWeight.ExtraBold),
    Font(R.font.inter_bold, FontWeight.Black)
)

private fun display(size: Int, weight: FontWeight = FontWeight.Bold, tracking: Double = -0.5) =
    TextStyle(fontFamily = SpaceGrotesk, fontWeight = weight, fontSize = size.sp, lineHeight = (size * 1.12).sp, letterSpacing = tracking.sp)

private fun body(size: Int, weight: FontWeight = FontWeight.Normal, line: Double = 1.45, tracking: Double = 0.0) =
    TextStyle(fontFamily = Inter, fontWeight = weight, fontSize = size.sp, lineHeight = (size * line).sp, letterSpacing = tracking.sp)

val Typography = Typography(
    displayLarge = display(56, tracking = -1.5),
    displayMedium = display(44, tracking = -1.2),
    displaySmall = display(36, tracking = -1.0),
    headlineLarge = display(32, tracking = -0.8),
    headlineMedium = display(28, tracking = -0.6),
    headlineSmall = display(24, tracking = -0.4),
    titleLarge = display(22, tracking = -0.3),
    titleMedium = body(16, FontWeight.SemiBold, line = 1.3),
    titleSmall = body(14, FontWeight.SemiBold, line = 1.3),
    bodyLarge = body(16),
    bodyMedium = body(14),
    bodySmall = body(12),
    labelLarge = body(14, FontWeight.SemiBold, line = 1.2, tracking = 0.1),
    labelMedium = body(12, FontWeight.SemiBold, line = 1.2, tracking = 0.3),
    labelSmall = body(11, FontWeight.SemiBold, line = 1.2, tracking = 0.8)
)
