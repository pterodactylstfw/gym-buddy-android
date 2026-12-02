package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.Coral
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pterodactylstfw.gymbuddy.viewmodel.SocialViewModel
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.Routine
import com.pterodactylstfw.gymbuddy.viewmodel.RoutinesViewModel
import com.pterodactylstfw.gymbuddy.viewmodel.WorkoutViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Calendar

@Composable
fun ShimmerPlaceholder(
    modifier: Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.outline.copy(alpha = alpha),
                shape = RoundedCornerShape(4.dp)
            )
    )
}

@Composable
fun DashboardScreen(
    navController: NavController,
    workoutViewModel: WorkoutViewModel,
    routinesViewModel: RoutinesViewModel,
    onStartWorkout: () -> Unit,
    onStartRoutine: (Routine, List<Exercise>) -> Unit,
    socialViewModel: SocialViewModel = viewModel()
) {
    val auth = Firebase.auth
    val scrollState = rememberScrollState()
    val weeklyDays by workoutViewModel.weeklyAttendanceDays.collectAsState()
    val routines by routinesViewModel.allRoutines.collectAsState()

    val unreadCount by socialViewModel.unreadNotificationsCount.collectAsState()
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> "Good morning,"
        in 12..17 -> "Good afternoon,"
        else -> "Good evening,"
    }

    val userName = auth.currentUser?.displayName ?: "User"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = greeting,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(onClick = { showNotificationsSheet = true }) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ) {
                                    Text("$unreadCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // weekly freq
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "WEEKLY FREQUENCY",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (weeklyDays == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ShimmerPlaceholder(
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(48.dp)
                            )
                            ShimmerPlaceholder(
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(18.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            ShimmerPlaceholder(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(CircleShape)
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$weeklyDays",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = " / 7",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                            )
                        }
                        Text(
                            text = "days trained this week",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Progress Bar
                        // 7 segmente, unul pe zi, umplute cu gradient
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(7) { day ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .then(
                                            if (day < weeklyDays!!) Modifier.background(EmberGradient)
                                            else Modifier.background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // routine shortcuts
            if (routines.isNotEmpty()) {
                Text(
                    text = "Quick Start",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(routines) { routine ->
                        val exercises by routinesViewModel.getExercisesForRoutine(routine.id).collectAsState(initial = emptyList())
                        RoutineShortcutCard(
                            routine = routine,
                            onClick = { onStartRoutine(routine, exercises) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ready to train card
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth().clickable { onStartWorkout() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmberGradient)
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "READY TO TRAIN",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Start New Workout",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start",
                            tint = Coral,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // quick actions
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.FitnessCenter,
                        title = "Routines",
                        subtitle = "Your splits",
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("routines") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Schedule,
                        title = "History",
                        subtitle = "Past sessions",
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("history") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.GridView,
                        title = "Exercises",
                        subtitle = "Full library",
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("catalog") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Settings,
                        title = "Settings",
                        subtitle = "Preferences",
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("settings") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            socialViewModel = socialViewModel,
            onDismissRequest = { showNotificationsSheet = false }
        )
    }
}

@Composable
fun RoutineShortcutCard(routine: Routine, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier
            .width(140.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                Icons.Default.FlashOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = routine.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
        }
    }
}
