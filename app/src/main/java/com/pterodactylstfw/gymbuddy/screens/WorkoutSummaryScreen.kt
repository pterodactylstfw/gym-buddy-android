package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import com.pterodactylstfw.gymbuddy.utils.shareBitmap
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.data.AppDatabase
import com.pterodactylstfw.gymbuddy.data.SocialRepository
import com.pterodactylstfw.gymbuddy.data.Workout
import com.pterodactylstfw.gymbuddy.data.WorkoutSet
import com.pterodactylstfw.gymbuddy.data.UserPreferences
import com.pterodactylstfw.gymbuddy.navigation.BottomNavItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSummaryScreen(
    workoutId: Int,
    database: AppDatabase,
    navController: NavController
) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context.applicationContext) }
    val isMetric by userPreferences.unitSystemMetricFlow.collectAsState(initial = true)

    val coroutineScope = rememberCoroutineScope()
    val socialRepository = remember { SocialRepository() }
    
    var workout by remember { mutableStateOf<Workout?>(null) }
    var sets by remember { mutableStateOf<List<WorkoutSet>>(emptyList()) }
    var exerciseNames by remember { mutableStateOf<List<String>>(emptyList()) }
    var isPublishing by remember { mutableStateOf(false) }
    var prNames by remember { mutableStateOf<List<String>>(emptyList()) }
    // "fotografiem" cardul cu gradient ca sa-l trimitem ca imagine
    val cardLayer = rememberGraphicsLayer()

    LaunchedEffect(workoutId) {
        val w = database.workoutDao().getWorkoutById(workoutId)
        workout = w
        if (w != null) {
            val s = database.workoutDao().getSetsForWorkoutSync(workoutId)
            sets = s
            
            // Get unique exercise names
            val exerciseIds = s.map { it.exerciseId }.distinct()
            val names = mutableListOf<String>()
            for (id in exerciseIds) {
                val name = database.exerciseDao().getExerciseNameById(id)
                if (name != null) names.add(name)
            }
            exerciseNames = names

            // recorduri noi: greutatea maxima de azi vs. tot ce a fost inainte de acest antrenament
            val prs = mutableListOf<String>()
            for (id in exerciseIds) {
                val before = database.workoutDao().getBestWeight(id, w.userId, workoutId) ?: continue
                val today = s.filter { it.exerciseId == id }.maxOfOrNull { it.weight } ?: continue
                if (today > before + 0.01) database.exerciseDao().getExerciseNameById(id)?.let { prs.add(it) }
            }
            prNames = prs
        }
    }

    val totalKg = sets.filter { it.isCompleted }.sumOf { it.weight * it.reps }
    val duration = workout?.durationMinutes ?: 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Workout Complete", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    TextButton(onClick = {
                        navController.navigate(BottomNavItem.Dashboard.route) {
                            popUpTo(BottomNavItem.Dashboard.route) { inclusive = true }
                        }
                    }) {
                        Text("Done", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        if (workout == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(80.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Congratulations!",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    fontFamily = SpaceGrotesk,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Text(
                    text = "You just crushed your ${workout?.name}!",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))

                // cardul de share: gradient Ember, arata bine si in feed
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            cardLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(cardLayer)
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmberGradient)
                            .padding(24.dp)
                    ) {
                    Text(
                        text = "GYMBUDDY",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Text(
                        text = workout?.name ?: "Workout",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val volumeValue = if (isMetric) {
                            "${String.format("%.1f", totalKg / 1000.0)}t"
                        } else {
                            val totalLbs = totalKg * 2.20462
                            if (totalLbs >= 1000.0) {
                                "${String.format("%.1f", totalLbs / 1000.0)}k lb"
                            } else {
                                "${totalLbs.toInt()} lb"
                            }
                        }
                        StatItem(label = "Volume", value = volumeValue, color = Color.White)
                        StatItem(label = "Duration", value = "${duration}m", color = Color.White)
                        StatItem(label = "Sets", value = "${sets.size}", color = Color.White)
                    }
                    if (prNames.isNotEmpty()) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "🔥 ${prNames.size} new PR${if (prNames.size > 1) "s" else ""}: ${prNames.joinToString(", ")}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                Button(
                    enabled = !isPublishing,
                    onClick = {
                        isPublishing = true
                        coroutineScope.launch {
                            val volumeStr = if (isMetric) {
                                "${String.format("%.1f", totalKg / 1000.0)}t"
                            } else {
                                val totalLbs = totalKg * 2.20462
                                if (totalLbs >= 1000.0) {
                                    "${String.format("%.1f", totalLbs / 1000.0)}k lb"
                                } else {
                                    "${totalLbs.toInt()} lb"
                                }
                            }
                            val prPart = if (prNames.isNotEmpty()) " • ${prNames.size} PR${if (prNames.size > 1) "s" else ""} 🔥" else ""
                            val statsStr = "$volumeStr volume • ${duration} min$prPart"
                            val success = socialRepository.publishPost(
                                workoutName = workout?.name ?: "Workout",
                                stats = statsStr,
                                exercises = exerciseNames
                            )
                            isPublishing = false
                            if (success) {
                                Toast.makeText(context, "Shared to Feed!", Toast.LENGTH_SHORT).show()
                                navController.navigate(BottomNavItem.Social.route) {
                                    popUpTo(BottomNavItem.Dashboard.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            } else {
                                Toast.makeText(context, "Failed to share.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SHARE TO FEED", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        coroutineScope.launch {
                            val bitmap = cardLayer.toImageBitmap().asAndroidBitmap()
                            shareBitmap(
                                context,
                                bitmap,
                                "Just finished ${workout?.name ?: "a workout"} on GymBuddy 💪 https://play.google.com/store/apps/details?id=${context.packageName}"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = CircleShape
                ) {
                    Text("Share as image", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        navController.navigate(BottomNavItem.Dashboard.route) {
                            popUpTo(BottomNavItem.Dashboard.route) { inclusive = true }
                        }
                    }
                ) {
                    Text("Skip", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color = MaterialTheme.colorScheme.primary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Black, fontFamily = SpaceGrotesk, fontSize = 28.sp, color = color)
        Text(label, fontSize = 12.sp, color = if (color == Color.White) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Medium)
    }
}
