package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import java.io.File
import com.pterodactylstfw.gymbuddy.utils.getAvatarModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.data.Routine
import com.pterodactylstfw.gymbuddy.data.Workout
import com.pterodactylstfw.gymbuddy.viewmodel.ProfileViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onSignOutSuccess: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val tabs = listOf("Workouts", "Routines", "Progress")
    val user = Firebase.auth.currentUser
    
    val workouts by viewModel.allWorkouts.collectAsState()
    val routines by viewModel.allRoutines.collectAsState()
    val totalVolume by viewModel.totalVolume.collectAsState()
    val totalWorkouts by viewModel.totalWorkouts.collectAsState()
    val workoutSummaries by viewModel.workoutSummaries.collectAsState()

    val isMetric by viewModel.unitSystemMetric.collectAsState()

    val age by viewModel.age.collectAsState()
    val weight by viewModel.weight.collectAsState()
    val experience by viewModel.experienceLevel.collectAsState()
    val profilePictureUri by viewModel.profilePictureUri.collectAsState()

    val followers by viewModel.followers.collectAsState()
    val following by viewModel.following.collectAsState()
    var showFollowersList by remember { mutableStateOf(false) }
    var selectedSocialTabIndex by remember { mutableIntStateOf(0) }

    var showPhotoMenu by remember { mutableStateOf(false) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.saveProfilePicture(context, uri)
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    IconButton(onClick = { navController.navigate("edit_profile") }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // header
            val experienceStr = experience.takeIf { it.isNotEmpty() } ?: "Athlete"
            val ageStr = if (age > 0) "$age yrs" else ""
            val weightStr = if (weight > 0f) {
                if (isMetric) "${weight.toInt()} kg" else "${(weight * 2.20462).toInt()} lbs"
            } else ""
            val subtitleParts = listOf(experienceStr, ageStr, weightStr).filter { it.isNotEmpty() }
            val subtitle = if (subtitleParts.isNotEmpty()) subtitleParts.joinToString(" • ") else "Welcome to GymBuddy!"

            ProfileHeader(
                displayName = user?.displayName ?: "User", 
                subtitle = subtitle, 
                workoutCount = totalWorkouts, 
                routineCount = routines.size,
                followersCount = followers.size,
                profilePictureUri = profilePictureUri,
                onPhotoClick = { showPhotoMenu = true },
                onFollowersClick = { showFollowersList = true }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // taburi: control segmentat tip pilula
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(4.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTabIndex == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .then(if (selected) Modifier.background(EmberGradient) else Modifier)
                            .clickable { selectedTabIndex = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // continut
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTabIndex) {
                    0 -> WorkoutsTabContent(workouts, workoutSummaries, isMetric, navController)
                    1 -> RoutinesTabContent(routines, navController)
                    2 -> ProgressTabContent(totalVolume, workouts, isMetric)
                }
            }
        }



        if (showFollowersList) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showFollowersList = false },
                containerColor = MaterialTheme.colorScheme.surface,
                sheetState = sheetState
            ) {
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f).padding(bottom = 32.dp)) {
                    TabRow(
                        selectedTabIndex = selectedSocialTabIndex,
                        containerColor = MaterialTheme.colorScheme.surface,
                        indicator = { tabPositions ->
                            if (selectedSocialTabIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[selectedSocialTabIndex]),
                                    color = MaterialTheme.colorScheme.primary,
                                    height = 2.dp
                                )
                            }
                        },
                        divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp) }
                    ) {
                        Tab(
                            selected = selectedSocialTabIndex == 0,
                            onClick = { selectedSocialTabIndex = 0 },
                            text = { Text("Followers", color = if (selectedSocialTabIndex == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary) }
                        )
                        Tab(
                            selected = selectedSocialTabIndex == 1,
                            onClick = { selectedSocialTabIndex = 1 },
                            text = { Text("Following", color = if (selectedSocialTabIndex == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary) }
                        )
                    }
                    
                    val currentList = if (selectedSocialTabIndex == 0) followers else following
                    val emptyMessage = if (selectedSocialTabIndex == 0) "No followers yet." else "You are not following anyone yet."

                    if (currentList.isEmpty()) {
                        Text(
                            text = emptyMessage,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        LazyColumn {
                            items(currentList) { user ->
                                ListItem(
                                    headlineContent = { Text(user.name, fontWeight = FontWeight.Bold) },
                                    supportingContent = { Text("@${user.username}") },
                                    leadingContent = {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (user.name.isNotEmpty()) user.name.take(1).uppercase() else "?",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        showFollowersList = false
                                        navController.navigate("other_user_profile/${user.userId}")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showPhotoMenu) {
            ModalBottomSheet(
                onDismissRequest = { showPhotoMenu = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
                ) {
                    Text(
                        text = "Profile Photo",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(16.dp)
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    ListItem(
                        headlineContent = { Text("Choose from Library") },
                        modifier = Modifier.clickable {
                            showPhotoMenu = false
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                    if (profilePictureUri.isNotEmpty()) {
                        ListItem(
                            headlineContent = { Text("Remove Photo", color = MaterialTheme.colorScheme.error) },
                            modifier = Modifier.clickable {
                                showPhotoMenu = false
                                viewModel.removeProfilePicture()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(
    displayName: String, 
    subtitle: String, 
    workoutCount: Int, 
    routineCount: Int,
    followersCount: Int,
    profilePictureUri: String,
    onPhotoClick: () -> Unit,
    onFollowersClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Poza de profil cu inel gradient
        Box(
            modifier = Modifier
                .size(112.dp)
                .border(3.dp, EmberGradient, CircleShape)
                .padding(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .clickable { onPhotoClick() },
            contentAlignment = Alignment.Center
        ) {
            val avatarModel = remember(profilePictureUri) { getAvatarModel(profilePictureUri) }
            if (avatarModel != null) {
                AsyncImage(
                    model = avatarModel,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = displayName,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileStat(count = workoutCount.toString(), label = "Workouts", modifier = Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(32.dp), color = MaterialTheme.colorScheme.outline)
            ProfileStat(count = routineCount.toString(), label = "Routines", modifier = Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(32.dp), color = MaterialTheme.colorScheme.outline)
            ProfileStat(
                count = followersCount.toString(),
                label = "Followers",
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onFollowersClick() }
            )
        }
    }
}

@Composable
fun ProfileStat(count: String, label: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(text = count, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        Text(text = label, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun WorkoutsTabContent(
    workouts: List<Workout>,
    summaries: Map<Int, com.pterodactylstfw.gymbuddy.data.dao.WorkoutSummary>,
    isMetric: Boolean,
    navController: NavController
) {
    if (workouts.isEmpty()) {
        EmptyTabPlaceholder(Icons.Default.History, "No workouts logged yet.")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(workouts.take(10), key = { it.id }) { workout ->
                WorkoutHistoryItem(
                    workout = workout,
                    summary = summaries[workout.id],
                    isMetric = isMetric,
                    onClick = { navController.navigate("workout_details/${workout.id}") }
                )
            }
            if (workouts.size > 10) {
                item {
                    TextButton(
                        onClick = { navController.navigate("history") },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text("See all ${workouts.size} workouts", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RoutinesTabContent(routines: List<Routine>, navController: NavController) {
    if (routines.isEmpty()) {
        EmptyTabPlaceholder(Icons.Default.FitnessCenter, "No routines created yet.")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(routines, key = { it.id }) { routine ->
                RoutineItem(
                    routine = routine,
                    onClick = { navController.navigate("routine_details/${routine.id}") }
                )
            }
        }
    }
}

@Composable
fun ProgressTabContent(totalVolume: Double, workouts: List<Workout>, isMetric: Boolean) {
    val zone = remember { java.time.ZoneId.systemDefault() }
    val days = remember(workouts) {
        workouts.map { java.time.Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() }.toSet()
    }
    val today = remember { java.time.LocalDate.now(zone) }
    val thisWeek = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val thisMonth = remember(days) { days.count { it.year == today.year && it.month == today.month } }
    val avgMinutes = remember(workouts) {
        workouts.map { it.durationMinutes }.filter { it > 0 }.takeIf { it.isNotEmpty() }?.average()?.toInt()
    }
    // saptamani consecutive cu cel putin un antrenament; saptamana curenta nu rupe seria daca e inca goala
    val weekStreak = remember(days) {
        val weeks = days.map { it.minusDays((it.dayOfWeek.value - 1).toLong()) }.toSet()
        var w = if (thisWeek in weeks) thisWeek else thisWeek.minusWeeks(1)
        var n = 0
        while (w in weeks) { n++; w = w.minusWeeks(1) }
        n
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(EmberGradient).padding(22.dp)
        ) {
            Text("TOTAL VOLUME", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
            val displayW = if (isMetric) totalVolume else totalVolume * 2.20462
            Text(
                text = "${"%,.0f".format(displayW)} ${if (isMetric) "kg" else "lbs"}",
                fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = SpaceGrotesk, color = Color.White
            )
            Text("lifted since you started", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProgressTile("Sessions", "${workouts.size}", Modifier.weight(1f))
            ProgressTile("This month", "$thisMonth", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProgressTile("Week streak", if (weekStreak > 0) "$weekStreak 🔥" else "0", Modifier.weight(1f))
            ProgressTile("Avg session", avgMinutes?.let { "$it min" } ?: "–", Modifier.weight(1f))
        }

        // harta de activitate: ultimele 12 saptamani, o coloana pe saptamana, Luni sus
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Last 12 weeks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                val recent = days.count { !it.isBefore(thisWeek.minusWeeks(11)) }
                Text("$recent training days", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (11 downTo 0).forEach { back ->
                    val weekStart = thisWeek.minusWeeks(back.toLong())
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        (0..6).forEach { d ->
                            val day = weekStart.plusDays(d.toLong())
                            val trained = day in days
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .then(
                                        when {
                                            trained -> Modifier.background(EmberGradient)
                                            day.isAfter(today) -> Modifier
                                            else -> Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressTile(label: String, value: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp)
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold)
    }
}
