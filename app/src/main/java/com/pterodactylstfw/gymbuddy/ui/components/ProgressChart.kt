package com.pterodactylstfw.gymbuddy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.pterodactylstfw.gymbuddy.data.dao.ProgressPoint
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import com.pterodactylstfw.gymbuddy.ui.theme.EmberSoftEnd
import com.pterodactylstfw.gymbuddy.ui.theme.EmberSoftStart

/** Greutatea maxima pe antrenament, in timp. Valorile vin in kg; convertim pentru afisare. */
@Composable
fun ProgressChart(points: List<ProgressPoint>, isMetric: Boolean, modifier: Modifier = Modifier) {
    val factor = if (isMetric) 1.0 else 2.20462
    val unit = if (isMetric) "kg" else "lb"
    fun fmt(v: Double) = (v * factor).let { if (it % 1.0 == 0.0) "${it.toInt()}" else "%.1f".format(it) }

    Column(modifier) {
        Text("Progress · last 3 months", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        if (points.size < 2) {
            Text(
                "Log this exercise in two workouts to see your progress here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            return@Column
        }
        val best = points.maxOf { it.weight }
        val change = points.last().weight - points.first().weight
        Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
            Text("${fmt(best)} $unit", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.width(8.dp))
            Text(
                when {
                    change > 0 -> "+${fmt(change)} $unit"
                    change < 0 -> "−${fmt(-change)} $unit"
                    else -> "steady"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Canvas(Modifier.fillMaxWidth().height(140.dp)) {
            val minW = points.minOf { it.weight }
            val range = (best - minW).takeIf { it > 0 } ?: 1.0
            val minT = points.first().date
            val spanT = (points.last().date - minT).takeIf { it > 0 } ?: 1L
            val pad = 8.dp.toPx()
            fun at(p: ProgressPoint) = Offset(
                x = pad + (size.width - 2 * pad) * ((p.date - minT).toFloat() / spanT),
                y = pad + (size.height - 2 * pad) * (1f - ((p.weight - minW) / range).toFloat())
            )
            val line = Path().apply {
                points.forEachIndexed { i, p -> at(p).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
            }
            val fill = Path().apply {
                addPath(line)
                lineTo(at(points.last()).x, size.height)
                lineTo(at(points.first()).x, size.height)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(EmberSoftStart.copy(alpha = 0.35f), EmberSoftEnd.copy(alpha = 0f))))
            drawPath(line, EmberGradient, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(EmberSoftStart, radius = 5.dp.toPx(), center = at(points.last()))
        }
    }
}
