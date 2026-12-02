package com.pterodactylstfw.gymbuddy.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.Routine
import com.pterodactylstfw.gymbuddy.ui.components.ExerciseAnimation
import com.pterodactylstfw.gymbuddy.ui.components.GradientButton
import com.pterodactylstfw.gymbuddy.ui.components.ScreenHeader
import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import com.pterodactylstfw.gymbuddy.viewmodel.RoutinesViewModel

@Composable
fun RoutineDetailScreen(
    routineId: Int,
    viewModel: RoutinesViewModel,
    onAddExercise: () -> Unit,
    onStart: (Routine, List<Exercise>) -> Unit,
    onBack: () -> Unit
) {
    val routine by viewModel.getRoutine(routineId).collectAsState(initial = null)
    val exercises by viewModel.getExercisesForRoutine(routineId).collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(
            title = routine?.name ?: "",
            subtitle = listOfNotNull(
                "${exercises.size} exercises",
                routine?.description?.takeIf { it.isNotBlank() }
            ).joinToString(" · "),
            onBack = onBack
        )

        if (exercises.isEmpty()) {
            Box(Modifier.weight(1f)) {
                EmptyTabPlaceholder(Icons.Default.FitnessCenter, "This routine is empty.\nAdd the exercises you want to do.")
            }
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(exercises, key = { _, ex -> ex.id }) { index, exercise ->
                    RoutineExerciseItem(
                        number = index + 1,
                        exercise = exercise,
                        onRemove = { viewModel.removeExerciseFromRoutine(routineId, exercise.id) }
                    )
                }
            }
        }

        // butoanele fixe de jos
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onAddExercise,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("Add exercise")
            }
            val r = routine
            if (r != null && exercises.isNotEmpty()) {
                GradientButton(
                    text = "Start workout",
                    onClick = { onStart(r, exercises) },
                    modifier = Modifier.fillMaxWidth(),
                    trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White) }
                )
            }
        }
    }
}

@Composable
fun RoutineExerciseItem(number: Int, exercise: Exercise, onRemove: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            ExerciseAnimation(
                url = exercise.gifUrl, contentDescription = null, animate = false, contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp))
            )
            Box(
                Modifier.align(Alignment.TopStart).padding(4.dp).size(20.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("$number", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(start = 14.dp).weight(1f)) {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, fontFamily = SpaceGrotesk)
            Text(
                exercise.targetMuscle.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, contentDescription = "Remove ${exercise.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
