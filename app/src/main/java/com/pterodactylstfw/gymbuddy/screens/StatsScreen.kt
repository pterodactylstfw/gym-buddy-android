package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.viewmodel.WorkoutViewModel
import com.pterodactylstfw.gymbuddy.viewmodel.ProfileViewModel
import com.pterodactylstfw.gymbuddy.data.dao.MuscleSetCount

@Composable
fun StatsScreen(navController: NavController, workoutViewModel: WorkoutViewModel, profileViewModel: ProfileViewModel) {
    val scrollState = rememberScrollState()
    val workoutsCount by workoutViewModel.workoutsCount.collectAsState()
    val totalVolume by workoutViewModel.totalVolume.collectAsState()
    val weight by profileViewModel.weight.collectAsState()
    val bodyFat by profileViewModel.bodyFat.collectAsState()
    val muscleMass by profileViewModel.muscleMass.collectAsState()
    val waistSize by profileViewModel.waistSize.collectAsState()

    val weeklyDays by workoutViewModel.weeklyAttendanceDays.collectAsState()
    val maxWeight by workoutViewModel.maxWeightLifted.collectAsState()
    val totalDuration by workoutViewModel.totalDurationMinutes.collectAsState()
    val muscleCounts by workoutViewModel.muscleSetCounts.collectAsState()
    val trainingFrequency by profileViewModel.trainingFrequency.collectAsState()
    val isMetric by profileViewModel.unitSystemMetric.collectAsState()

    var showBodyCompDialog by remember { mutableStateOf<String?>(null) }
    var bodyCompInputValue by remember { mutableStateOf("") }

    val displayVolume = if (isMetric) totalVolume else totalVolume * 2.20462
    val formattedVolume = if (displayVolume >= 1000) {
        "%.1fK".format(displayVolume / 1000)
    } else {
        displayVolume.toInt().toString()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Your training at a glance",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = { navController.navigate("settings") }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // main stats
            // hero: obiectivul saptamanal ca inel + total antrenamente
            val goal = if (trainingFrequency > 0) trainingFrequency else 4
            val weeklyDaysSafe = weeklyDays ?: 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(EmberGradient)
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("THIS WEEK", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            if (weeklyDays == null) "--" else "$weeklyDaysSafe",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Text(
                            " / $goal days",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Text(
                        text = when {
                            weeklyDays == null -> "Loading..."
                            weeklyDaysSafe >= goal -> "Goal hit. Keep the streak alive."
                            else -> "${goal - weeklyDaysSafe} more to hit your goal"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "$workoutsCount workouts logged in total",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(88.dp)) {
                    CircularProgressIndicator(
                        progress = { (weeklyDaysSafe.toFloat() / goal).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeWidth = 8.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        "${((weeklyDaysSafe.toFloat() / goal) * 100).toInt().coerceAtMost(100)}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGrotesk),
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val displayW = if (isMetric) weight else weight * 2.20462f
                val weightValueStr = if (displayW > 0f) {
                    if (displayW == displayW.toInt().toFloat()) displayW.toInt().toString() else "%.1f".format(displayW)
                } else "--"
                StatCard(
                    title = "WEIGHT",
                    value = weightValueStr,
                    unit = if (isMetric) "kg" else "lbs",
                    footer = "From Profile",
                    hasEditIcon = true,
                    modifier = Modifier.weight(1f)
                )
                val relStrength = if (weight > 0f && maxWeight > 0f) {
                    "%.2f".format(maxWeight / weight)
                } else "--"

                StatCard(
                    title = "RELATIVE STRENGTH",
                    value = relStrength,
                    footer = "times your bodyweight",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // body composition
            Text(
                text = "Body composition",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BodyCompCard("BODY FAT", if (bodyFat.isNotEmpty()) "$bodyFat %" else "Tap to add") {
                    showBodyCompDialog = "BODY FAT"
                    bodyCompInputValue = bodyFat
                }
                BodyCompCard("MUSCLE", if (muscleMass.isNotEmpty()) "$muscleMass kg" else "Tap to add") {
                    showBodyCompDialog = "MUSCLE"
                    bodyCompInputValue = muscleMass
                }
                BodyCompCard("WAIST", if (waistSize.isNotEmpty()) "$waistSize cm" else "Tap to add") {
                    showBodyCompDialog = "WAIST"
                    bodyCompInputValue = waistSize
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // muscle focus
            MuscleFocusCard(muscleCounts, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            // volume, calories
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    title = "VOLUME",
                    value = formattedVolume,
                    footer = if (isMetric) "Total kg lifted" else "Total lbs lifted",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "EST. CALORIES",
                    value = "%,d".format(totalDuration * 6),
                    footer = "total burned",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // areas to focus
            AreasToFocusCard(muscleCounts)

            Spacer(modifier = Modifier.height(80.dp))
        }

        if (showBodyCompDialog != null) {
            AlertDialog(
                onDismissRequest = { showBodyCompDialog = null },
                title = { Text("Update $showBodyCompDialog") },
                text = {
                    OutlinedTextField(
                        value = bodyCompInputValue,
                        onValueChange = { bodyCompInputValue = it },
                        label = { Text("Value") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        when (showBodyCompDialog) {
                            "BODY FAT" -> profileViewModel.updateBodyComposition(bodyFat = bodyCompInputValue, muscleMass = null, waistSize = null)
                            "MUSCLE" -> profileViewModel.updateBodyComposition(bodyFat = null, muscleMass = bodyCompInputValue, waistSize = null)
                            "WAIST" -> profileViewModel.updateBodyComposition(bodyFat = null, muscleMass = null, waistSize = bodyCompInputValue)
                        }
                        showBodyCompDialog = null
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBodyCompDialog = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    unit: String = "",
    footer: String,
    footerColor: Color? = null,
    hasEditIcon: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                if (hasEditIcon) {
                    Icon(
                        imageVector = Icons.Outlined.MonitorWeight,
                        contentDescription = "Edit",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = SpaceGrotesk,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (unit.isNotEmpty()) {
                    Text(
                        text = " $unit",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Text(
                text = footer,
                color = footerColor ?: MaterialTheme.colorScheme.secondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun BodyCompCard(title: String, value: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .width(128.dp)
            .height(110.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = " $title",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                color = if (value == "Tap to add") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                fontSize = if (value == "Tap to add") 14.sp else 20.sp,
                fontWeight = if (value == "Tap to add") FontWeight.Normal else FontWeight.Bold
            )
        }
    }
}

@Composable
fun MuscleFocusCard(muscleCounts: List<MuscleSetCount>, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "MUSCLE FOCUS",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (muscleCounts.isEmpty()) {
                Text("Log workouts to see your focus", color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
            } else {
                val totalSets = muscleCounts.sumOf { it.setCount }.toFloat().coerceAtLeast(1f)
                muscleCounts.take(4).forEach { count ->
                    MuscleBar(count.bodyPart, "${count.setCount} sets", count.setCount / totalSets)
                }
            }
        }
    }
}

@Composable
fun MuscleBar(name: String, sets: String, progress: Float) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = sets, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(EmberGradient)
            )
        }
    }
}

@Composable
fun AreasToFocusCard(muscleCounts: List<MuscleSetCount>) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "AREAS TO FOCUS",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            val allMuscles = listOf("chest", "back", "legs", "shoulders", "arms", "core")
            val trainedCategories = muscleCounts.map { it.bodyPart.lowercase() }.map { muscle ->
                when {
                    muscle.contains("arm") -> "arms"
                    muscle.contains("waist") || muscle.contains("core") || muscle.contains("abs") -> "core"
                    muscle.contains("leg") || muscle.contains("calv") || muscle.contains("glute") || muscle.contains("thigh") -> "legs"
                    else -> muscle
                }
            }
            val untrained = allMuscles.filter { it !in trainedCategories }
            
            if (untrained.isEmpty() && muscleCounts.size >= 2) {
                // Toate sunt antrenate, alege cele cu cele mai putine seturi
                val lowest = muscleCounts.takeLast(2)
                lowest.forEach { 
                    FocusRow(it.bodyPart.replaceFirstChar { c -> c.uppercase() }, "Needs more volume") 
                    Spacer(modifier = Modifier.height(12.dp))
                }
            } else if (untrained.isNotEmpty()) {
                untrained.take(2).forEach { 
                    FocusRow(it.replaceFirstChar { c -> c.uppercase() }, "Undertrained") 
                    Spacer(modifier = Modifier.height(12.dp))
                }
            } else {
                 Text("Log workouts to identify areas to focus", color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun FocusRow(area: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(com.pterodactylstfw.gymbuddy.ui.theme.WarningOrange))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = area, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = status, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp)
    }
}
