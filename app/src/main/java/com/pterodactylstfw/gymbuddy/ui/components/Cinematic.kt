package com.pterodactylstfw.gymbuddy.ui.components

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.pterodactylstfw.gymbuddy.ui.theme.*
import androidx.compose.foundation.clickable
import kotlin.math.cos
import kotlin.math.sin

/** Ecranele "cinematice" (intro, login, register) arata mereu in modul intunecat. */
val CinematicText = DarkTextPrimary
val CinematicMuted = DarkTextSecondary

/**
 * Fundal "aurora": trei pete mari de lumina care se misca lent.
 * [tint] schimba nuanta principala (animat), ca fiecare pas din onboarding sa aiba alt "mood".
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    tint: Color = Ember,
    content: @Composable BoxScope.() -> Unit
) {
    val main by animateColorAsState(tint, tween(1200), label = "auroraTint")
    val t by rememberInfiniteTransition(label = "aurora").animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing)),
        label = "auroraPhase"
    )

    ForceLightSystemBarIcons()

    Box(modifier.fillMaxSize().background(DarkBackground)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val r = maxOf(w, h) * 0.55f
            fun blob(color: Color, cx: Float, cy: Float, radius: Float, a: Float) = drawCircle(
                brush = Brush.radialGradient(listOf(color.copy(alpha = a), Color.Transparent), Offset(cx, cy), radius),
                radius = radius,
                center = Offset(cx, cy)
            )
            blob(main, w * (0.15f + 0.15f * cos(t)), h * (0.12f + 0.06f * sin(t)), r, 0.55f)
            blob(Coral, w * (0.95f + 0.1f * sin(t * 1.3f)), h * (0.45f + 0.1f * cos(t)), r * 0.8f, 0.35f)
            blob(Gold, w * (0.3f + 0.2f * sin(t * 0.7f)), h * (1.05f + 0.05f * cos(t * 1.1f)), r * 0.9f, 0.18f)
            // vignieta: tine textul lizibil peste lumini
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, DarkBackground.copy(alpha = 0.85f)), startY = h * 0.35f))
        }
        content()
    }
}

/** Pe ecranele cinematice iconitele din status bar trebuie sa fie albe, indiferent de tema. */
@Composable
fun ForceLightSystemBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(Unit) {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        val prevStatus = controller.isAppearanceLightStatusBars
        val prevNav = controller.isAppearanceLightNavigationBars
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        onDispose {
            controller.isAppearanceLightStatusBars = prevStatus
            controller.isAppearanceLightNavigationBars = prevNav
        }
    }
}

/** Butonul principal: pilula cu gradient Ember. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .heightIn(min = 56.dp)
            .clip(CircleShape)
            .background(EmberGradient)
            .semantics { role = Role.Button }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = Color.White, style = MaterialTheme.typography.titleMedium)
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
    }
}
