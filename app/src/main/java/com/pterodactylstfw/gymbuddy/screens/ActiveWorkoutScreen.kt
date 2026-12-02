package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.draw.clip
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pterodactylstfw.gymbuddy.ui.theme.SuccessGreen
import com.pterodactylstfw.gymbuddy.ui.theme.WarningOrange
import com.pterodactylstfw.gymbuddy.viewmodel.ActiveWorkoutViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    onAddExerciseClick: () -> Unit,
    onFinishClick: (Int?) -> Unit,
    onCancelClick: () -> Unit
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var setToDelete by remember { mutableStateOf<Pair<Int, Int>?>(null) } // Pair(exerciseIndex, setIndex)

    val activeExercises by viewModel.activeExercises.collectAsState()
    val workoutName by viewModel.workoutName.collectAsState()
    val elapsedTime by viewModel.elapsedTime.collectAsState()
    val restTimeRemaining by viewModel.restTimeRemaining.collectAsState()

    // statistici live pentru header
    val allSets = activeExercises.flatMap { it.sets }
    val doneSets = allSets.count { it.isCompleted }
    val volume = allSets.filter { it.isCompleted }
        .sumOf { (it.weight.toDoubleOrNull() ?: 0.0) * (it.reps.toIntOrNull() ?: 0) }
    val isMetric by viewModel.unitSystemMetric.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // header: inchide / timer mare / finish
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cancel Workout", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EmberGradient)
                        .clickable { showFinishDialog = true }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Finish", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    elapsedTime,
                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onBackground
                )
                BasicTextField(
                    value = workoutName,
                    onValueChange = { viewModel.updateWorkoutName(it) },
                    textStyle = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (workoutName.isEmpty()) {
                            Text("Name this workout", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.titleLarge)
                        }
                        innerTextField()
                    }
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatChip("${activeExercises.size}", "exercises")
                    StatChip("$doneSets/${allSets.size}", "sets")
                    StatChip(
                        if (isMetric) "${volume.toInt()}" else "${(volume * 2.20462).toInt()}",
                        if (isMetric) "kg" else "lb"
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(activeExercises) { exerciseIndex, activeExercise ->
                    val previousSetsMap by viewModel.previousSets.collectAsState()
                    val prevSets = previousSetsMap[activeExercise.exercise.id] ?: emptyList()

                    ExerciseCard(
                        exerciseIndex = exerciseIndex,
                        activeExercise = activeExercise,
                        viewModel = viewModel,
                        prevSets = prevSets,
                        onLongClickSet = { setIndex ->
                            if (activeExercise.sets.size > 1) {
                                setToDelete = Pair(exerciseIndex, setIndex)
                            }
                        }
                    )
                }
                item {
                    OutlinedButton(
                        onClick = onAddExerciseClick,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Add exercise", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // timer de pauza: pilula cu gradient si progres
            restTimeRemaining?.let { remaining ->
                var total by remember { mutableIntStateOf(remaining) }
                if (remaining > total) total = remaining
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(CircleShape)
                        .background(EmberGradient)
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                        CircularProgressIndicator(
                            progress = { remaining / total.toFloat() },
                            modifier = Modifier.fillMaxSize(),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 3.dp
                        )
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("REST", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        Text(
                            "${remaining / 60}:${String.format("%02d", remaining % 60)}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                            color = Color.White
                        )
                    }
                    TextButton(onClick = { viewModel.stopRestTimer() }) {
                        Text("Skip", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        if (showCancelDialog) {
            AlertDialog(
                onDismissRequest = { showCancelDialog = false },
                title = { Text("Cancel Workout?") },
                text = { Text("Are you sure you want to cancel? All unsaved progress will be lost.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCancelDialog = false
                            onCancelClick()
                        }
                    ) {
                        Text("Yes, Cancel", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCancelDialog = false }) {
                        Text("Keep Working Out")
                    }
                }
            )
        }

        if (showFinishDialog) {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                title = { Text("Finish Workout?") },
                text = { Text("Are you sure you want to finish and save this workout session?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showFinishDialog = false
                            viewModel.finishWorkout { workoutId -> onFinishClick(workoutId) }
                        }
                    ) {
                        Text("Finish", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFinishDialog = false }) {
                        Text("Keep Working Out")
                    }
                }
            )
        }

        if (setToDelete != null) {
            AlertDialog(
                onDismissRequest = { setToDelete = null },
                title = { Text("Delete Set?") },
                text = { Text("Are you sure you want to delete Set ${setToDelete!!.second + 1}?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val (eIdx, sIdx) = setToDelete!!
                            viewModel.removeSetFromExercise(eIdx, sIdx)
                            setToDelete = null
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { setToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun StatChip(value: String, label: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGrotesk), color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExerciseCard(
    exerciseIndex: Int,
    activeExercise: com.pterodactylstfw.gymbuddy.viewmodel.ActiveExercise,
    viewModel: ActiveWorkoutViewModel,
    prevSets: List<com.pterodactylstfw.gymbuddy.data.WorkoutSet>,
    onLongClickSet: (Int) -> Unit
) {
    val done = activeExercise.sets.count { it.isCompleted }
    val total = activeExercise.sets.size
    val allDone = total > 0 && done == total

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header exercitiu: numar, nume, progres
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(
                            if (allDone) Modifier.background(EmberGradient)
                            else Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (allDone) {
                        Icon(Icons.Default.Check, contentDescription = "All sets done", tint = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Text("${exerciseIndex + 1}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGrotesk), color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = activeExercise.exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                    Text(
                        "$done of $total sets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { viewModel.removeExercise(exerciseIndex) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Exercise", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val isMetric by viewModel.unitSystemMetric.collectAsState()
            val bestWeights by viewModel.bestWeights.collectAsState()
            val previousBestKg = bestWeights[activeExercise.exercise.id]

            // labels pentru coloane
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Text("SET", modifier = Modifier.width(36.dp), color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.weight(1f))
                Text(if (isMetric) "KG" else "LBS", modifier = Modifier.width(72.dp), color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(8.dp))
                Text("REPS", modifier = Modifier.width(72.dp), color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(52.dp))
            }
            Spacer(Modifier.height(6.dp))

            // randurile pentru seturi
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            activeExercise.sets.forEachIndexed { setIndex, activeSet ->
                val isCompleted = activeSet.isCompleted
                val prevSet = prevSets.getOrNull(setIndex)

                val weightPlaceholder = prevSet?.let {
                    val displayW = if (isMetric) it.weight else it.weight * 2.20462
                    if (displayW % 1 == 0.0) displayW.toInt().toString() else "%.1f".format(displayW)
                } ?: ""
                val repsPlaceholder = prevSet?.reps?.toString() ?: ""

                val typeColor = when(activeSet.setType) {
                    "W" -> WarningOrange
                    "D" -> SuccessGreen
                    "F" -> MaterialTheme.colorScheme.tertiary
                    else -> if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                }

                val hasData = activeSet.weight.isNotEmpty() || activeSet.reps.isNotEmpty()
                val rowAlpha = if (isCompleted || hasData) 1f else 0.7f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
                        )
                        .combinedClickable(
                            onClick = { /* managed by field focus */ },
                            onLongClick = { onLongClickSet(setIndex) }
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .alpha(rowAlpha),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Numar set + tip (atinge ca sa schimbi: N -> W -> D -> F)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(typeColor.copy(alpha = 0.15f))
                            .clickable {
                                val nextType = when (activeSet.setType) {
                                    "N" -> "W"
                                    "W" -> "D"
                                    "D" -> "F"
                                    else -> "N"
                                }
                                viewModel.updateSet(exerciseIndex, setIndex, setType = nextType)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (activeSet.setType == "N") "${setIndex + 1}" else activeSet.setType,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SpaceGrotesk,
                            fontSize = 15.sp,
                            color = typeColor
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    SetInputField(
                        value = activeSet.weight,
                        placeholder = weightPlaceholder,
                        onValueChange = { newValue ->
                            val filtered = newValue.filter { it.isDigit() || it == '.' }
                            viewModel.updateSet(exerciseIndex, setIndex, weight = filtered)
                        },
                        isCompleted = isCompleted
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    SetInputField(
                        value = activeSet.reps,
                        placeholder = repsPlaceholder,
                        onValueChange = { newValue ->
                            val filtered = newValue.filter { it.isDigit() }
                            viewModel.updateSet(exerciseIndex, setIndex, reps = filtered)
                        },
                        isCompleted = isCompleted
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // record nou: greutatea depaseste tot ce a ridicat inainte (doar daca exista istoric)
                    val setKg = activeSet.weight.toDoubleOrNull()?.let { if (isMetric) it else it / 2.20462 }
                    val isPr = isCompleted && previousBestKg != null && setKg != null && setKg > previousBestKg + 0.01

                    // bifa: gradient cand setul e gata
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .then(
                                if (isCompleted) Modifier.background(EmberGradient)
                                else Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            .clickable {
                                viewModel.updateSet(exerciseIndex, setIndex, isCompleted = !isCompleted)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPr) {
                            Text("PR", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = if (isCompleted) "Mark set not done" else "Mark set done",
                                tint = if (isCompleted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            }

            // Buton de adaugat set nou
            TextButton(
                onClick = { viewModel.addSetToExercise(exerciseIndex) },
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add set", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun SetInputField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    isCompleted: Boolean
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier
            .width(72.dp)
            .height(44.dp)
            .background(
                if (isCompleted) Color.Transparent else MaterialTheme.colorScheme.background,
                RoundedCornerShape(14.dp)
            ),
        textStyle = TextStyle(
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        ),
        singleLine = true,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    // valoarea din antrenamentul trecut, ca indiciu
                    Text(
                        text = placeholder,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                }
                innerTextField()
            }
        }
    )
}
