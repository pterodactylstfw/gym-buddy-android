package com.pterodactylstfw.gymbuddy.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.Routine
import com.pterodactylstfw.gymbuddy.ui.components.ExerciseAnimation
import com.pterodactylstfw.gymbuddy.ui.components.GradientButton
import com.pterodactylstfw.gymbuddy.ui.components.ScreenHeader
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import com.pterodactylstfw.gymbuddy.viewmodel.RoutinesViewModel

@Composable
fun RoutinesScreen(
    navController: NavController,
    viewModel: RoutinesViewModel,
    onStartRoutine: (Routine, List<Exercise>) -> Unit
) {
    val routines by viewModel.allRoutines.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Routine?>(null) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(
            title = "Routines",
            subtitle = "Your saved workouts, one tap to start",
            onBack = { navController.popBackStack() },
            actions = {
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.clip(CircleShape).background(EmberGradient)
                ) { Icon(Icons.Default.Add, contentDescription = "New routine", tint = Color.White) }
            }
        )
        if (routines.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.weight(1f, fill = false)) {
                    EmptyTabPlaceholder(Icons.Default.FitnessCenter, "No routines yet.\nSave your favourite workouts to start them in one tap.")
                }
                GradientButton(text = "Create a routine", onClick = { showAddDialog = true }, modifier = Modifier.fillMaxWidth())
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(routines, key = { it.id }) { routine ->
                    val exercises by viewModel.getExercisesForRoutine(routine.id).collectAsState(initial = emptyList())
                    RoutineItem(
                        routine = routine,
                        exercises = exercises,
                        onDelete = { toDelete = routine },
                        onStart = { onStartRoutine(routine, exercises) },
                        onClick = { navController.navigate("routine_details/${routine.id}") }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddRoutineDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, desc ->
                viewModel.createRoutine(name, desc)
                showAddDialog = false
            }
        )
    }

    toDelete?.let { routine ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete \"${routine.name}\"?") },
            text = { Text("The routine will be removed. Your past workouts stay in your history.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteRoutine(routine); toDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun RoutineItem(
    routine: Routine,
    exercises: List<Exercise>? = null,
    onDelete: (() -> Unit)? = null,
    onStart: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(routine.name, style = MaterialTheme.typography.titleLarge, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val sub = buildList {
                    if (exercises != null) add("${exercises.size} exercises")
                    if (routine.description.isNotBlank()) add(routine.description)
                }.joinToString(" · ")
                if (sub.isNotEmpty()) {
                    Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete routine", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (!exercises.isNullOrEmpty() || onStart != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // miniaturi suprapuse ale primelor exercitii
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                    exercises.orEmpty().take(4).forEach { ex ->
                        ExerciseAnimation(
                            url = ex.gifUrl, contentDescription = null, animate = false, contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .border(2.dp, MaterialTheme.colorScheme.surfaceContainer, CircleShape)
                                .clip(CircleShape)
                        )
                    }
                    val more = (exercises?.size ?: 0) - 4
                    if (more > 0) {
                        Box(
                            Modifier.size(40.dp).border(2.dp, MaterialTheme.colorScheme.surfaceContainer, CircleShape)
                                .clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) { Text("+$more", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
                    }
                }
                if (onStart != null && !exercises.isNullOrEmpty()) {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(EmberGradient)
                            .clickable(onClickLabel = "Start ${routine.name}", onClick = onStart)
                            .padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Start", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddRoutineDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text("New routine", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name, e.g. Push day") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            GradientButton(text = "Create", enabled = name.isNotBlank(), onClick = { if (name.isNotBlank()) onConfirm(name.trim(), desc.trim()) })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    )
}
