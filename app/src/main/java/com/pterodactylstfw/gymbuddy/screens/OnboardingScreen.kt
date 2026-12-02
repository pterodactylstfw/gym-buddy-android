package com.pterodactylstfw.gymbuddy.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.ui.components.*
import com.pterodactylstfw.gymbuddy.ui.theme.*
import com.pterodactylstfw.gymbuddy.viewmodel.OnboardingViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

// Pasii onboarding-ului. INTRO si FINALE nu sunt intrebari (nu apar in bara de progres).
private enum class Step(val tint: Color) {
    INTRO(Ember), GENDER(Coral), AGE(Ember), HEIGHT(Gold), WEIGHT(Coral),
    TARGET(Ember), GOAL(Coral), EXPERIENCE(Gold), FREQUENCY(Ember), FINALE(Coral)
}

private val QuestionSteps = Step.entries.filter { it != Step.INTRO && it != Step.FINALE }

@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: OnboardingViewModel,
    onFinish: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.loadProfileData() }

    val age by viewModel.age.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val weight by viewModel.weight.collectAsState()
    val targetWeight by viewModel.targetWeight.collectAsState()
    val height by viewModel.height.collectAsState()
    val goal by viewModel.fitnessGoal.collectAsState()
    val experience by viewModel.experienceLevel.collectAsState()
    val frequency by viewModel.trainingFrequency.collectAsState()

    var step by rememberSaveable { mutableStateOf(Step.INTRO) }
    var forward by remember { mutableStateOf(true) }
    fun go(to: Step) { forward = to.ordinal > step.ordinal; step = to }
    fun next() = go(Step.entries[(step.ordinal + 1).coerceAtMost(Step.FINALE.ordinal)])
    fun back() = go(Step.entries[(step.ordinal - 1).coerceAtLeast(0)])

    BackHandler(enabled = step != Step.INTRO) { back() }

    // valorile riglelor: pornesc de la ce e salvat sau de la o valoare tipica
    var ageValue by rememberSaveable(age) { mutableIntStateOf(age ?: 25) }
    var heightValue by rememberSaveable(height) { mutableIntStateOf(height ?: 175) }
    var weightHalfKg by rememberSaveable(weight) { mutableIntStateOf(((weight ?: 75f) * 2).toInt()) }
    var targetHalfKg by rememberSaveable(targetWeight, weight) {
        mutableIntStateOf(((targetWeight ?: weight ?: 75f) * 2).toInt())
    }

    AuroraBackground(tint = step.tint) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            if (step != Step.INTRO) {
                TopBar(
                    step = step,
                    onBack = ::back,
                    onSkip = { viewModel.saveOnboardingData { onFinish() } }
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val dir = if (forward) 1 else -1
                    (fadeIn(tween(500, delayMillis = 120)) + slideInVertically(tween(600, easing = EaseOutCubic)) { it / 8 * dir })
                        .togetherWith(fadeOut(tween(250)) + slideOutVertically(tween(300)) { -it / 12 * dir })
                },
                modifier = Modifier.weight(1f),
                label = "onboardingStep"
            ) { s ->
                when (s) {
                    Step.INTRO -> IntroScene(onStart = ::next)

                    Step.GENDER -> ChoiceQuestion(
                        title = "Who's lifting today?",
                        subtitle = "Helps us estimate strength standards and calorie burn.",
                        options = listOf(
                            Choice("Male", Icons.Default.Male),
                            Choice("Female", Icons.Default.Female),
                            Choice("Other", Icons.Default.Person)
                        ),
                        selected = gender,
                        onSelect = { viewModel.updateGender(it); next() }
                    )

                    Step.AGE -> RulerQuestion(
                        title = "How old are you?",
                        subtitle = "Recovery changes with age. We'll factor that in.",
                        range = 13..90, value = ageValue, onValueChange = { ageValue = it },
                        display = { "$it" }, unit = "years",
                        onContinue = { viewModel.updateAge(ageValue); next() }
                    )

                    Step.HEIGHT -> RulerQuestion(
                        title = "How tall are you?",
                        subtitle = "Used for BMI and body metrics.",
                        range = 120..220, value = heightValue, onValueChange = { heightValue = it },
                        display = { "$it" }, unit = "cm",
                        onContinue = { viewModel.updateHeight(heightValue); next() }
                    )

                    Step.WEIGHT -> RulerQuestion(
                        title = "What do you weigh?",
                        subtitle = "Your starting point. Only you can see it.",
                        range = 70..400, value = weightHalfKg, onValueChange = { weightHalfKg = it },
                        display = ::halfKg, unit = "kg", majorEvery = 20, midEvery = 10,
                        onContinue = {
                            viewModel.updateWeight(weightHalfKg / 2f)
                            if (targetWeight == null) targetHalfKg = weightHalfKg
                            next()
                        }
                    )

                    Step.TARGET -> RulerQuestion(
                        title = "Where are you headed?",
                        subtitle = "Your target weight. Skip it if you just want to get stronger.",
                        range = 70..400, value = targetHalfKg, onValueChange = { targetHalfKg = it },
                        display = ::halfKg, unit = "kg", majorEvery = 20, midEvery = 10,
                        caption = {
                            val diff = (targetHalfKg - weightHalfKg) / 2f
                            when {
                                diff > 0 -> "+${halfKg((diff * 2).toInt())} kg to gain"
                                diff < 0 -> "${halfKg((-diff * 2).toInt())} kg to lose"
                                else -> "Maintain your weight"
                            }
                        },
                        onContinue = { viewModel.updateTargetWeight(targetHalfKg / 2f); next() }
                    )

                    Step.GOAL -> ChoiceQuestion(
                        title = "What are you chasing?",
                        subtitle = "We'll shape your dashboard around it.",
                        options = listOf(
                            Choice("Build Muscle", Icons.Default.FitnessCenter, "Hypertrophy, progressive overload"),
                            Choice("Lose Weight", Icons.Default.LocalFireDepartment, "Burn more, keep your strength"),
                            Choice("Keep Fit", Icons.Default.Favorite, "Stay consistent and healthy"),
                            Choice("Increase Endurance", Icons.AutoMirrored.Filled.DirectionsRun, "Go longer, recover faster")
                        ),
                        selected = goal,
                        onSelect = { viewModel.updateFitnessGoal(it); next() }
                    )

                    Step.EXPERIENCE -> ChoiceQuestion(
                        title = "How long have you been training?",
                        subtitle = "No wrong answers. Everyone starts somewhere.",
                        options = listOf(
                            Choice("Beginner", Icons.Default.SignalCellularAlt1Bar, "Less than a year"),
                            Choice("Intermediate", Icons.Default.SignalCellularAlt2Bar, "1 to 3 years"),
                            Choice("Advanced", Icons.Default.SignalCellularAlt, "3+ years, I know my maxes")
                        ),
                        selected = experience,
                        onSelect = { viewModel.updateExperienceLevel(it); next() }
                    )

                    Step.FREQUENCY -> FrequencyQuestion(
                        selected = frequency,
                        onSelect = { viewModel.updateTrainingFrequency(it) },
                        onContinue = ::next
                    )

                    Step.FINALE -> FinaleScene(
                        goal = goal, experience = experience, frequency = frequency,
                        height = height, weight = weight, targetWeight = targetWeight,
                        onFinish = { viewModel.saveOnboardingData { onFinish() } }
                    )
                }
            }
        }
    }
}

private fun halfKg(v: Int): String = if (v % 2 == 0) "${v / 2}" else "${v / 2}.5"

// ---------- Bara de sus: inapoi, progres tip "stories", skip ----------

@Composable
private fun TopBar(step: Step, onBack: () -> Unit, onSkip: () -> Unit) {
    val index = QuestionSteps.indexOf(step) // -1 pe FINALE
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CinematicText)
        }
        Row(
            Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .semantics { contentDescription = if (index >= 0) "Step ${index + 1} of ${QuestionSteps.size}" else "Done" },
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            QuestionSteps.forEachIndexed { i, _ ->
                val fill by animateFloatAsState(
                    when {
                        index < 0 || i < index -> 1f
                        i == index -> 0.5f
                        else -> 0f
                    },
                    tween(500), label = "segment"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(CinematicText.copy(alpha = 0.18f))
                ) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(fill).background(EmberGradient))
                }
            }
        }
        TextButton(onClick = onSkip) {
            Text("Skip", color = CinematicMuted, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---------- Intro ----------

@Composable
private fun IntroScene(onStart: () -> Unit) {
    val lines = listOf("Every rep.", "Every PR.", "Better with friends.")
    var revealed by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(400)
        while (revealed < lines.size + 1) {
            revealed++
            delay(850)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            // atingerea sare peste animatie
            .clickable(interactionSource = null, indication = null) { revealed = lines.size + 1 },
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            "GYMBUDDY",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 4.sp),
            color = Ember,
            modifier = Modifier.padding(bottom = 20.dp)
        )
        lines.forEachIndexed { i, line ->
            val visible = revealed > i
            val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(700), label = "lineAlpha")
            val offset by animateFloatAsState(if (visible) 0f else 24f, tween(700, easing = EaseOutCubic), label = "lineOffset")
            Text(
                text = line,
                style = MaterialTheme.typography.displayMedium,
                color = if (i == lines.lastIndex) Ember else CinematicText,
                modifier = Modifier.graphicsLayer { this.alpha = alpha; translationY = offset * density }
            )
        }
        Spacer(Modifier.height(20.dp))
        val ctaVisible = revealed > lines.size
        val ctaAlpha by animateFloatAsState(if (ctaVisible) 1f else 0f, tween(600), label = "cta")
        Text(
            "Answer 8 quick questions and we'll set up your training space.",
            style = MaterialTheme.typography.bodyLarge,
            color = CinematicMuted,
            modifier = Modifier.alpha(ctaAlpha)
        )
        Spacer(Modifier.height(32.dp))
        GradientButton(
            text = "Let's go",
            onClick = onStart,
            enabled = ctaVisible,
            modifier = Modifier.fillMaxWidth().alpha(ctaAlpha),
            trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White) }
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ---------- Schelet comun pentru intrebari ----------

@Composable
private fun Question(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().padding(top = 24.dp)) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = CinematicText)
        Spacer(Modifier.height(12.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = CinematicMuted)
        Spacer(Modifier.height(32.dp))
        content()
    }
}

// ---------- Alegeri pe carduri mari ----------

private data class Choice(val value: String, val icon: ImageVector, val hint: String? = null)

@Composable
private fun ChoiceQuestion(
    title: String,
    subtitle: String,
    options: List<Choice>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var pending by remember { mutableStateOf<String?>(null) }
    // mica pauza ca utilizatorul sa vada selectia inainte sa treaca mai departe
    LaunchedEffect(pending) {
        pending?.let { delay(320); onSelect(it) }
    }

    Question(title, subtitle) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEachIndexed { i, option ->
                val isSelected = (pending ?: selected) == option.value
                var appeared by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { delay(80L * i); appeared = true }
                val enter by animateFloatAsState(if (appeared) 1f else 0f, tween(450, easing = EaseOutCubic), label = "cardIn")
                val scale by animateFloatAsState(if (isSelected) 1.02f else 1f, spring(dampingRatio = 0.5f), label = "cardScale")

                Row(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = enter; translationY = (1 - enter) * 40f }
                        .scale(scale)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isSelected) Ember.copy(alpha = 0.16f) else DarkSurface.copy(alpha = 0.7f))
                        .border(
                            BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Ember else DarkDivider),
                            RoundedCornerShape(24.dp)
                        )
                        .selectable(selected = isSelected, role = Role.RadioButton, enabled = pending == null) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            pending = option.value
                        }
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape)
                            .background(if (isSelected) EmberGradient else androidx.compose.ui.graphics.SolidColor(DarkSurfaceHigh)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(option.icon, null, tint = if (isSelected) Color.White else CinematicText, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(option.value, style = MaterialTheme.typography.titleLarge, color = CinematicText)
                        option.hint?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = CinematicMuted)
                        }
                    }
                    AnimatedVisibility(isSelected, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                        Icon(Icons.Default.CheckCircle, null, tint = Ember)
                    }
                }
            }
        }
    }
}

// ---------- Rigla (fara tastatura) ----------

@Composable
private fun RulerQuestion(
    title: String,
    subtitle: String,
    range: IntRange,
    value: Int,
    onValueChange: (Int) -> Unit,
    display: (Int) -> String,
    unit: String,
    onContinue: () -> Unit,
    majorEvery: Int = 10,
    midEvery: Int = 5,
    caption: (() -> String)? = null
) {
    Question(title, subtitle) {
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                display(value),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 88.sp, lineHeight = 88.sp),
                color = CinematicText
            )
            Spacer(Modifier.width(8.dp))
            Text(unit, style = MaterialTheme.typography.titleLarge, color = Ember, modifier = Modifier.padding(bottom = 14.dp))
        }
        caption?.let {
            Text(it(), style = MaterialTheme.typography.bodyLarge, color = CinematicMuted,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(28.dp))
        RulerPicker(range, value, onValueChange, majorEvery, midEvery, display, unit)
        Spacer(Modifier.weight(1f))
        GradientButton(
            text = "Continue",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
            trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White) }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
internal fun RulerPicker(
    range: IntRange,
    value: Int,
    onValueChange: (Int) -> Unit,
    majorEvery: Int,
    midEvery: Int,
    display: (Int) -> String,
    unit: String,
    tickColor: Color = CinematicText,
    labelColor: Color = CinematicMuted
) {
    val tickWidth = 14.dp
    val haptic = LocalHapticFeedback.current
    val state = rememberLazyListState(initialFirstVisibleItemIndex = (value - range.first).coerceIn(0, range.count() - 1))
    val tickPx = with(LocalDensity.current) { tickWidth.toPx() }
    val scope = rememberCoroutineScope()
    val currentValue by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onValueChange)
    // butoanele +/- si TalkBack muta rigla; colectorul de mai jos actualizeaza valoarea
    fun moveTo(v: Int) = scope.launch { state.animateScrollToItem((v - range.first).coerceIn(0, range.count() - 1)) }

    // valoarea de sub indicator = elementul cel mai apropiat de centru
    LaunchedEffect(state) {
        snapshotFlow {
            state.firstVisibleItemIndex + if (state.firstVisibleItemScrollOffset > tickPx / 2) 1 else 0
        }
            .distinctUntilChanged()
            .collect { idx ->
                val v = (range.first + idx).coerceIn(range)
                if (v != currentValue) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                currentOnChange(v)
            }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton(Icons.Default.Remove, "Decrease") { moveTo(value - 1) }
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .height(96.dp)
                .semantics {
                    stateDescription = "${display(value)} $unit"
                    progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), range.first.toFloat()..range.last.toFloat())
                    setProgress { moveTo(it.toInt()); true }
                },
            contentAlignment = Alignment.Center
        ) {
            val side = maxWidth / 2 - tickWidth / 2
            LazyRow(
                state = state,
                flingBehavior = rememberSnapFlingBehavior(state),
                contentPadding = PaddingValues(horizontal = side),
                modifier = Modifier.fillMaxSize()
            ) {
                items(range.count()) { i ->
                    val v = range.first + i
                    val major = (v % majorEvery) == 0
                    val mid = (v % midEvery) == 0
                    Column(
                        Modifier.width(tickWidth).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .width(if (major) 2.dp else 1.dp)
                                .height(if (major) 40.dp else if (mid) 28.dp else 18.dp)
                                .background(tickColor.copy(alpha = if (major) 0.8f else 0.35f))
                        )
                        if (major) {
                            Text(
                                display(v), style = MaterialTheme.typography.labelSmall, color = labelColor,
                                softWrap = false, modifier = Modifier.padding(top = 6.dp).requiredWidth(40.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            // indicatorul fix din centru
            Box(
                Modifier.align(Alignment.TopCenter).width(4.dp).height(52.dp)
                    .clip(CircleShape).background(EmberGradient)
            )
        }
        StepButton(Icons.Default.Add, "Increase") { moveTo(value + 1) }
    }
}

@Composable
private fun StepButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(40.dp).clip(CircleShape).background(DarkSurface.copy(alpha = 0.7f))
    ) {
        Icon(icon, contentDescription = label, tint = CinematicText)
    }
}

// ---------- Frecventa: 7 zile ----------

@Composable
private fun FrequencyQuestion(selected: Int?, onSelect: (Int) -> Unit, onContinue: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Question(
        title = "How many days a week?",
        subtitle = "Pick a rhythm you can actually keep. You can change it anytime."
    ) {
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (1..7).forEach { d ->
                val on = selected != null && d <= selected
                val scale by animateFloatAsState(if (d == selected) 1.15f else 1f, spring(dampingRatio = 0.45f), label = "day")
                Box(
                    Modifier
                        .size(42.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (on) EmberGradient else androidx.compose.ui.graphics.SolidColor(DarkSurface.copy(alpha = 0.7f)))
                        .border(1.dp, if (on) Color.Transparent else DarkDivider, CircleShape)
                        .selectable(selected = d == selected, role = Role.RadioButton) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelect(d)
                        }
                        .semantics { contentDescription = "$d days per week" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("$d", style = MaterialTheme.typography.titleMedium, color = if (on) Color.White else CinematicText)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        AnimatedContent(selected, label = "freqCaption") { s ->
            Text(
                text = when (s) {
                    null -> " "
                    1, 2 -> "A gentle start. Consistency beats intensity."
                    3, 4 -> "The sweet spot for most lifters."
                    5 -> "Serious commitment. Don't skip rest."
                    else -> "Beast mode. Recovery is part of training."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = CinematicMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.weight(1f))
        GradientButton(
            text = "Continue",
            onClick = onContinue,
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth(),
            trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White) }
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ---------- Final: "construim planul" ----------

@Composable
private fun FinaleScene(
    goal: String,
    experience: String,
    frequency: Int?,
    height: Int?,
    weight: Float?,
    targetWeight: Float?,
    onFinish: () -> Unit
) {
    val items = buildList {
        if (goal.isNotEmpty()) add("Goal" to goal)
        if (experience.isNotEmpty()) add("Level" to experience)
        frequency?.let { add("Rhythm" to "$it days / week") }
        if (height != null && weight != null && height > 0) {
            val bmi = weight / ((height / 100f) * (height / 100f))
            add("BMI" to String.format(java.util.Locale.US, "%.1f", bmi))
        }
        if (weight != null && targetWeight != null && targetWeight != weight) {
            add("Target" to "${formatKg(weight)} → ${formatKg(targetWeight)} kg")
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(2200, easing = EaseInOutCubic)) }
    val done = progress.value >= 1f

    Column(Modifier.fillMaxSize().padding(top = 24.dp)) {
        AnimatedContent(done, label = "finaleTitle") { d ->
            Text(
                if (d) "You're all set." else "Building your space…",
                style = MaterialTheme.typography.displaySmall,
                color = CinematicText
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "${(progress.value * 100).toInt()}%",
            style = MaterialTheme.typography.headlineSmall,
            color = Ember
        )
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(CinematicText.copy(alpha = 0.15f))) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(progress.value).background(EmberGradient))
        }
        Spacer(Modifier.height(32.dp))

        items.forEachIndexed { i, (label, value) ->
            val shown = progress.value > (i + 1f) / (items.size + 1)
            val a by animateFloatAsState(if (shown) 1f else 0f, tween(400), label = "row")
            Row(
                Modifier.fillMaxWidth().graphicsLayer { alpha = a; translationX = (1 - a) * 30f }.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = Ember, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = CinematicMuted, modifier = Modifier.width(72.dp))
                Text(value, style = MaterialTheme.typography.titleMedium, color = CinematicText)
            }
        }

        Spacer(Modifier.weight(1f))
        GradientButton(
            text = "Enter GymBuddy",
            onClick = onFinish,
            enabled = done,
            modifier = Modifier.fillMaxWidth().alpha(if (done) 1f else 0.4f),
            trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White) }
        )
        Spacer(Modifier.height(24.dp))
    }
}

private fun formatKg(v: Float) = if (v % 1f == 0f) "${v.toInt()}" else String.format(java.util.Locale.US, "%.1f", v)
