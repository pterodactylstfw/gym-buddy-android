package com.pterodactylstfw.gymbuddy.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pterodactylstfw.gymbuddy.data.AppDatabase
import com.pterodactylstfw.gymbuddy.data.UserPreferences
import com.pterodactylstfw.gymbuddy.data.Workout
import com.pterodactylstfw.gymbuddy.data.WorkoutSet
import com.pterodactylstfw.gymbuddy.ui.components.ExerciseAnimation
import com.pterodactylstfw.gymbuddy.ui.components.ScreenHeader
import com.pterodactylstfw.gymbuddy.ui.theme.Ember
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorkoutDetailScreen(workoutId: Int, database: AppDatabase, onBack: () -> Unit) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context.applicationContext) }
    val isMetric by userPreferences.unitSystemMetricFlow.collectAsState(initial = true)

    val workout by produceState<Workout?>(null, workoutId) { value = database.workoutDao().getWorkoutById(workoutId) }
    val sets by database.workoutDao().getSetsforWorkout(workoutId).collectAsState(initial = emptyList())
    val grouped = remember(sets) { sets.groupBy { it.exerciseId }.toList() }
    val ids = remember(grouped) { grouped.map { it.first } }
    val exercises by remember(ids) {
        if (ids.isEmpty()) flowOf(emptyList()) else database.exerciseDao().getExercisesByIds(ids)
    }.collectAsState(initial = emptyList())
    val byId = remember(exercises) { exercises.associateBy { it.id } }

    val done = sets.filter { it.isCompleted }
    val volume = done.sumOf { it.weight * it.reps }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "Workout", onBack = onBack)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WorkoutHero(
                    workout = workout,
                    stats = listOf(
                        "Duration" to (workout?.durationMinutes?.takeIf { it > 0 }?.let { "$it min" } ?: "–"),
                        "Volume" to formatVolume(volume, isMetric),
                        "Sets" to "${done.size}"
                    )
                )
            }
            if (sets.isEmpty()) {
                item {
                    Text(
                        "No sets were saved for this workout.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
            items(grouped, key = { it.first }) { (exerciseId, exerciseSets) ->
                val ex = byId[exerciseId]
                ExerciseLogCard(
                    name = ex?.name ?: "…",
                    imageUrl = ex?.gifUrl,
                    sets = exerciseSets.sortedBy { it.setNumber },
                    isMetric = isMetric
                )
            }
        }
    }
}

@Composable
private fun WorkoutHero(workout: Workout?, stats: List<Pair<String, String>>) {
    val dateText = workout?.let { SimpleDateFormat("EEEE, MMM d · HH:mm", Locale.getDefault()).format(Date(it.date)) } ?: ""
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(EmberGradient)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(dateText, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
        Text(
            workout?.name?.ifBlank { "Untitled workout" } ?: "",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.White
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            stats.forEach { (label, value) ->
                Column(Modifier.weight(1f)) {
                    Text(value, style = MaterialTheme.typography.titleLarge, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                }
            }
        }
    }
}

@Composable
private fun ExerciseLogCard(name: String, imageUrl: String?, sets: List<WorkoutSet>, isMetric: Boolean) {
    val unit = if (isMetric) "kg" else "lbs"
    fun w(kg: Double): String {
        val v = if (isMetric) kg else kg * 2.20462
        return if (v % 1 == 0.0) "${v.toInt()}" else String.format(Locale.US, "%.1f", v)
    }
    // setul cel mai greu (la egalitate, cel cu mai multe repetari)
    val top = sets.filter { it.isCompleted }.maxWithOrNull(compareBy<WorkoutSet> { it.weight }.thenBy { it.reps })

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (imageUrl != null) {
                ExerciseAnimation(
                    url = imageUrl, contentDescription = null, animate = false, contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${sets.size} sets" + (top?.let { " · top ${w(it.weight)} $unit × ${it.reps}" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        sets.forEach { set ->
            val isTop = set == top
            Row(
                Modifier
                    .fillMaxWidth()
                    .alpha(if (set.isCompleted) 1f else 0.45f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isTop) Ember.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(26.dp).clip(CircleShape)
                        .then(if (isTop) Modifier.background(EmberGradient) else Modifier.background(MaterialTheme.colorScheme.surfaceContainer)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (set.setType == "N") "${set.setNumber}" else set.setType,
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                        color = if (isTop) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "${w(set.weight)} $unit",
                    style = MaterialTheme.typography.titleSmall, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text("× ${set.reps}", style = MaterialTheme.typography.titleSmall, fontFamily = SpaceGrotesk, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (isTop) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.EmojiEvents, contentDescription = "Top set", tint = Ember, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
