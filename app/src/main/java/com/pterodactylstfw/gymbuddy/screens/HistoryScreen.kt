package com.pterodactylstfw.gymbuddy.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.data.UserPreferences
import com.pterodactylstfw.gymbuddy.data.Workout
import com.pterodactylstfw.gymbuddy.data.dao.WorkoutSummary
import com.pterodactylstfw.gymbuddy.ui.components.ScreenHeader
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import com.pterodactylstfw.gymbuddy.viewmodel.HistoryViewModel
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel
) {
    val workouts by viewModel.workoutHistory.collectAsState()
    val summaries by viewModel.summaries.collectAsState()
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context.applicationContext) }
    val isMetric by prefs.unitSystemMetricFlow.collectAsState(initial = true)

    // grupam pe luni: "December 2026" -> antrenamente
    val byMonth = remember(workouts) {
        val fmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        workouts.groupBy { fmt.format(Date(it.date)) }.toList()
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(
            title = "History",
            subtitle = if (workouts.isEmpty()) null else "${workouts.size} workouts logged",
            onBack = { navController.popBackStack() }
        )
        if (workouts.isEmpty()) {
            EmptyTabPlaceholder(Icons.Default.History, "No workouts yet.\nYour finished sessions will show up here.")
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                byMonth.forEach { (month, list) ->
                    item(key = "m_$month") {
                        val volume = list.sumOf { summaries[it.id]?.volume ?: 0.0 }
                        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
                            Text(month, style = MaterialTheme.typography.titleMedium, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(
                                "${list.size} sessions · ${formatVolume(volume, isMetric)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(list, key = { it.id }) { workout ->
                        WorkoutHistoryItem(
                            workout = workout,
                            summary = summaries[workout.id],
                            isMetric = isMetric,
                            onClick = { navController.navigate("workout_details/${workout.id}") }
                        )
                    }
                }
            }
        }
    }
}

/** 12450 kg -> "12.4t", 850 kg -> "850 kg"; in lbs la fel, cu "k lbs". */
fun formatVolume(kg: Double, isMetric: Boolean): String {
    val v = if (isMetric) kg else kg * 2.20462
    return when {
        isMetric && v >= 1000 -> String.format(Locale.US, "%.1ft", v / 1000)
        !isMetric && v >= 1000 -> String.format(Locale.US, "%.1fk lbs", v / 1000)
        else -> "${v.toInt()} ${if (isMetric) "kg" else "lbs"}"
    }
}

@Composable
fun WorkoutHistoryItem(
    workout: Workout,
    summary: WorkoutSummary? = null,
    isMetric: Boolean = true,
    onClick: () -> Unit
) {
    val date = remember(workout.date) { Date(workout.date) }
    val day = remember(date) { SimpleDateFormat("d", Locale.getDefault()).format(date) }
    val dow = remember(date) { SimpleDateFormat("EEE", Locale.getDefault()).format(date).uppercase() }
    val time = remember(date) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(date) }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // calendarul mic din stanga
        Column(
            Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(EmberGradient),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(dow, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
            Text(day, style = MaterialTheme.typography.titleLarge, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                workout.name.ifBlank { "Untitled workout" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniChip(if (workout.durationMinutes > 0) "${workout.durationMinutes} min" else time)
                if (summary != null) {
                    MiniChip("${summary.exercises} ex")
                    MiniChip(formatVolume(summary.volume, isMetric))
                }
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MiniChip(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun EmptyTabPlaceholder(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}
