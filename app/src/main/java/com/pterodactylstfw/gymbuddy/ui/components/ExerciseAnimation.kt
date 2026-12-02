package com.pterodactylstfw.gymbuddy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

/**
 * free-exercise-db are 2 poze pe exercitiu (…/0.jpg = start, …/1.jpg = final).
 * Le alternam cu un fade scurt, ca sa arate ca un GIF. Gratuit si fara licenta.
 */
@Composable
fun ExerciseAnimation(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    animate: Boolean = true // in liste lungi punem false: doar prima poza, fara animatie
) {
    if (!animate) {
        AsyncImage(model = url, contentDescription = contentDescription, contentScale = contentScale, modifier = modifier.background(Color.White))
        return
    }
    val second = url.replace("/0.jpg", "/1.jpg")
    val fade by rememberInfiniteTransition(label = "exerciseFrames").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2400
                0f at 0
                0f at 900
                1f at 1200 using FastOutSlowInEasing
                1f at 2100
                0f at 2400 using FastOutSlowInEasing
            }
        ),
        label = "frameFade"
    )
    // pozele au fundal alb; il pastram ca sa nu apara margini pe tema inchisa
    Box(modifier.background(Color.White)) {
        AsyncImage(model = url, contentDescription = contentDescription, contentScale = contentScale, modifier = Modifier.fillMaxSize())
        if (second != url) {
            AsyncImage(model = second, contentDescription = null, contentScale = contentScale, modifier = Modifier.fillMaxSize().graphicsLayer { alpha = fade })
        }
    }
}
