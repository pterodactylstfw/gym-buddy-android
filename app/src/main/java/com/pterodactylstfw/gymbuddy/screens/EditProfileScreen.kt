package com.pterodactylstfw.gymbuddy.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.ui.components.GradientButton
import com.pterodactylstfw.gymbuddy.ui.theme.Ember
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import com.pterodactylstfw.gymbuddy.viewmodel.ProfileViewModel
import java.util.Locale
import kotlin.math.roundToInt

private const val LB = 2.20462f

// Ce camp editam in foaia de jos cu rigla
private enum class Metric { AGE, HEIGHT, WEIGHT, TARGET }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val context = LocalContext.current

    val currentAge by viewModel.age.collectAsState()
    val currentGender by viewModel.gender.collectAsState()
    val currentWeight by viewModel.weight.collectAsState()
    val currentTargetWeight by viewModel.targetWeight.collectAsState()
    val currentHeight by viewModel.height.collectAsState()
    val currentGoal by viewModel.fitnessGoal.collectAsState()
    val currentExperience by viewModel.experienceLevel.collectAsState()
    val currentFrequency by viewModel.trainingFrequency.collectAsState()
    val isMetric by viewModel.unitSystemMetric.collectAsState()

    // null = inca neincarcat / necompletat; greutatile sunt mereu in kg
    var age by remember { mutableStateOf<Int?>(null) }
    var gender by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf<Float?>(null) }
    var targetKg by remember { mutableStateOf<Float?>(null) }
    var height by remember { mutableStateOf<Int?>(null) }
    var goal by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var frequency by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<Metric?>(null) }

    // valorile vin din flow-uri pe rand; completam fiecare camp o singura data
    LaunchedEffect(currentAge, currentGender, currentWeight, currentTargetWeight, currentHeight, currentGoal, currentExperience, currentFrequency) {
        if (age == null && currentAge > 0) age = currentAge
        if (gender.isEmpty()) gender = currentGender
        if (weightKg == null && currentWeight > 0f) weightKg = currentWeight
        if (targetKg == null && currentTargetWeight > 0f) targetKg = currentTargetWeight
        if (height == null && currentHeight > 0) height = currentHeight
        if (goal.isEmpty()) goal = currentGoal
        if (experience.isEmpty()) experience = currentExperience
        if (frequency == 0 && currentFrequency > 0) frequency = currentFrequency
    }

    fun weightText(kg: Float?): String = kg?.let {
        val v = if (isMetric) it else it * LB
        if (v % 1f == 0f) "${v.toInt()}" else String.format(Locale.US, "%.1f", v)
    } ?: "Not set"
    val wUnit = if (isMetric) "kg" else "lbs"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // ecranul principal aplica deja marginile sistemului
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Box(
                Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                GradientButton(
                    text = "Save changes",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val a = age; val w = weightKg; val h = height
                        if (a == null || w == null || h == null) {
                            Toast.makeText(context, "Please set your age, height and weight.", Toast.LENGTH_SHORT).show()
                            return@GradientButton
                        }
                        viewModel.saveProfileData(
                            age = a,
                            gender = gender,
                            weight = w,
                            targetWeight = targetKg ?: 0f,
                            height = h,
                            fitnessGoal = goal,
                            experienceLevel = experience,
                            trainingFrequency = frequency,
                            onSuccess = {
                                Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        )
                    }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer)
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Edit profile", style = MaterialTheme.typography.headlineMedium, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold)
                    Text("Tune the numbers behind your plan", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Rezumat live: greutate -> tinta si BMI
            BodySummary(weightKg, targetKg, height, ::weightText, wUnit)

            SectionLabel("Body")
            PillGroup(
                options = listOf("Male" to Icons.Default.Male, "Female" to Icons.Default.Female, "Other" to Icons.Default.Person),
                selected = gender,
                onSelect = { gender = it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile("Age", age?.toString() ?: "Not set", "years", Modifier.weight(1f)) { editing = Metric.AGE }
                MetricTile("Height", height?.toString() ?: "Not set", "cm", Modifier.weight(1f)) { editing = Metric.HEIGHT }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile("Weight", weightText(weightKg), wUnit, Modifier.weight(1f)) { editing = Metric.WEIGHT }
                MetricTile("Target", weightText(targetKg), wUnit, Modifier.weight(1f)) { editing = Metric.TARGET }
            }

            SectionLabel("Goal")
            val goals = listOf(
                Triple("Build Muscle", Icons.Default.FitnessCenter, "Get bigger"),
                Triple("Lose Weight", Icons.Default.LocalFireDepartment, "Burn fat"),
                Triple("Keep Fit", Icons.Default.Favorite, "Stay healthy"),
                Triple("Increase Endurance", Icons.AutoMirrored.Filled.DirectionsRun, "Go longer")
            )
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                goals.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (value, icon, hint) ->
                            GoalTile(value, hint, icon, goal == value, Modifier.weight(1f)) { goal = value }
                        }
                    }
                }
            }

            SectionLabel("Experience")
            PillGroup(
                options = listOf(
                    "Beginner" to Icons.Default.SignalCellularAlt1Bar,
                    "Intermediate" to Icons.Default.SignalCellularAlt2Bar,
                    "Advanced" to Icons.Default.SignalCellularAlt
                ),
                selected = experience,
                onSelect = { experience = it }
            )

            SectionLabel("Days per week")
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
                (1..7).forEach { d ->
                    val on = d <= frequency
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .then(if (on) Modifier.background(EmberGradient) else Modifier.background(MaterialTheme.colorScheme.surfaceContainer))
                            .selectable(selected = d == frequency, role = Role.RadioButton) { frequency = d },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$d", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    // Foaia de jos cu rigla, aceeasi ca in onboarding
    editing?.let { metric ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        // greutatile: in kg pe jumatati (35–200 kg), in lbs pe unitati (70–450 lbs)
        val weightRange = if (isMetric) 70..400 else 70..450
        fun toTicks(kg: Float) = if (isMetric) (kg * 2).roundToInt() else (kg * LB).roundToInt()
        fun fromTicks(t: Int) = if (isMetric) t / 2f else t / LB
        fun tickLabel(t: Int) = if (!isMetric) "$t" else if (t % 2 == 0) "${t / 2}" else "${t / 2}.5"

        var temp by remember(metric) {
            mutableIntStateOf(
                when (metric) {
                    Metric.AGE -> age ?: 25
                    Metric.HEIGHT -> height ?: 175
                    Metric.WEIGHT -> toTicks(weightKg ?: 75f)
                    Metric.TARGET -> toTicks(targetKg ?: weightKg ?: 75f)
                }
            )
        }
        ModalBottomSheet(
            onDismissRequest = { editing = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val (title, unit) = when (metric) {
                    Metric.AGE -> "Age" to "years"
                    Metric.HEIGHT -> "Height" to "cm"
                    Metric.WEIGHT -> "Weight" to wUnit
                    Metric.TARGET -> "Target weight" to wUnit
                }
                val isWeight = metric == Metric.WEIGHT || metric == Metric.TARGET
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(if (isWeight) tickLabel(temp) else "$temp", style = MaterialTheme.typography.displayLarge, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold)
                    Text(" $unit", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 10.dp))
                }
                RulerPicker(
                    range = when (metric) {
                        Metric.AGE -> 13..90
                        Metric.HEIGHT -> 120..220
                        else -> weightRange
                    },
                    value = temp,
                    onValueChange = { temp = it },
                    majorEvery = if (isWeight) (if (isMetric) 20 else 10) else 10,
                    midEvery = if (isWeight) (if (isMetric) 10 else 5) else 5,
                    display = { if (isWeight) tickLabel(it) else "$it" },
                    unit = unit,
                    tickColor = MaterialTheme.colorScheme.onSurface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GradientButton(
                    text = "Done",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        when (metric) {
                            Metric.AGE -> age = temp
                            Metric.HEIGHT -> height = temp
                            Metric.WEIGHT -> weightKg = fromTicks(temp)
                            Metric.TARGET -> targetKg = fromTicks(temp)
                        }
                        editing = null
                    }
                )
            }
        }
    }
}

@Composable
private fun BodySummary(weightKg: Float?, targetKg: Float?, height: Int?, weightText: (Float?) -> String, unit: String) {
    val bmi = if (weightKg != null && height != null && height > 0) weightKg / ((height / 100f) * (height / 100f)) else null
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(EmberGradient)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("NOW", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                Text("${weightText(weightKg)} $unit", style = MaterialTheme.typography.headlineSmall, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White.copy(alpha = 0.75f))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("TARGET", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                Text(if (targetKg != null) "${weightText(targetKg)} $unit" else "Just get strong", style = MaterialTheme.typography.headlineSmall, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End)
            }
        }
        if (bmi != null) {
            val label = when {
                bmi < 18.5f -> "Underweight"
                bmi < 25f -> "Healthy range"
                bmi < 30f -> "Overweight"
                else -> "Obese range"
            }
            Text(
                "BMI ${String.format(Locale.US, "%.1f", bmi)} · $label",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.18f)).padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp)
    )
}

@Composable
private fun MetricTile(label: String, value: String, unit: String, modifier: Modifier, onClick: () -> Unit) {
    val set = value != "Not set"
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClickLabel = "Edit $label", onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Icon(Icons.Default.Edit, null, tint = Ember, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                style = if (set) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold,
                color = if (set) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (set) Text(" $unit", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 5.dp))
        }
    }
}

@Composable
private fun PillGroup(options: List<Pair<String, ImageVector>>, selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, icon) ->
            val on = value == selected
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .then(if (on) Modifier.background(EmberGradient) else Modifier)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(value) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val c = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                Icon(icon, null, tint = c, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(value, style = MaterialTheme.typography.labelLarge, color = c, maxLines = 1)
            }
        }
    }
}

@Composable
private fun GoalTile(value: String, hint: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .clip(shape)
            .background(if (selected) Ember.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainer)
            .then(if (selected) Modifier.border(2.dp, EmberGradient, shape) else Modifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape)
                .then(if (selected) Modifier.background(EmberGradient) else Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
