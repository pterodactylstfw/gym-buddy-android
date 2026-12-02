package com.pterodactylstfw.gymbuddy.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.ExerciseCatalog
import com.pterodactylstfw.gymbuddy.data.ExerciseGroup
import com.pterodactylstfw.gymbuddy.data.ExerciseGroups
import com.pterodactylstfw.gymbuddy.ui.components.GradientButton
import com.pterodactylstfw.gymbuddy.ui.components.ProgressChart
import com.pterodactylstfw.gymbuddy.data.dto.ExerciseDto
import com.pterodactylstfw.gymbuddy.ui.components.ExerciseAnimation
import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import com.pterodactylstfw.gymbuddy.viewmodel.ExerciseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCatalogScreen(
    viewModel: ExerciseViewModel,
    onExerciseSelected: ((Exercise) -> Unit)? = null,
    onBack: (() -> Unit)? = null
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var selectedExerciseToShow by remember { mutableStateOf<Pair<Exercise, ExerciseGroup?>?>(null) }

    // variantele aceleiasi miscari (ex. Bench Press cu bara/gantere/aparat) apar ca un singur card
    val tiles = remember(exercises) {
        val shownGroups = mutableSetOf<String>()
        exercises.mapNotNull { e ->
            val group = ExerciseGroups.groupOf(e.id)
            when {
                group == null -> e to null
                shownGroups.add(group.name) -> e to group
                else -> null
            }
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // header + cautare + filtre ocupa toata latimea
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(top = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(
                                if (onExerciseSelected != null) "Add exercise" else "Library",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                "${tiles.size} exercises",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    SearchPill(searchQuery, viewModel::onSearchQueryChanged)
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { category ->
                            val isSelected = (category == "All" && selectedCategory == null) || (category == selectedCategory)
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .then(
                                        if (isSelected) Modifier.background(EmberGradient)
                                        else Modifier.background(MaterialTheme.colorScheme.surface)
                                    )
                                    .clickable { viewModel.onCategorySelected(category) }
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }

            if (tiles.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "No exercises match your search.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(vertical = 48.dp, horizontal = 8.dp)
                    )
                }
            }

            items(tiles, key = { it.first.id }) { (exercise, group) ->
                ExerciseTile(
                    exercise = exercise,
                    group = group,
                    onClick = {
                        // o miscare cu variante deschide detaliul, ca sa alegi echipamentul
                        if (onExerciseSelected != null && group == null) onExerciseSelected(exercise)
                        else selectedExerciseToShow = exercise to group
                    }
                )
            }
        }

        selectedExerciseToShow?.let { (exercise, group) ->
            ExerciseDetailSheet(
                viewModel = viewModel,
                exercise = exercise,
                group = group,
                onAdd = onExerciseSelected?.let { select -> { chosen: Exercise -> selectedExerciseToShow = null; select(chosen) } },
                onDismiss = { selectedExerciseToShow = null }
            )
        }
    }
}

@Composable
private fun SearchPill(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Search 800+ exercises", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Clear search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp).clip(CircleShape).clickable { onQueryChange("") }
            )
        }
    }
}

private fun Exercise.muscleLabel(): String = when {
    targetMuscle != "Unknown" && bodyPart != "Unknown" && bodyPart != targetMuscle -> "$bodyPart · $targetMuscle"
    targetMuscle != "Unknown" -> targetMuscle
    bodyPart != "Unknown" -> bodyPart
    else -> "Full Body"
}

@Composable
fun ExerciseTile(exercise: Exercise, group: ExerciseGroup? = null, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
    ) {
        Box {
            ExerciseAnimation(
                url = exercise.gifUrl,
                contentDescription = group?.name ?: exercise.name,
                contentScale = ContentScale.Crop,
                animate = false,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.1f)
            )
            if (group != null) {
                Text(
                    "${group.variants.size} variants",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                group?.name ?: exercise.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(Modifier.height(4.dp))
            Text(
                exercise.muscleLabel(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FriendsBoard(board: List<ExerciseViewModel.BoardEntry>?, isMetric: Boolean) {
    Text("You vs friends", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
    Spacer(Modifier.height(8.dp))
    when {
        board == null -> Text("Loading…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        board.none { !it.isYou } -> Text(
            "Follow friends to see who lifts the most on this exercise.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            board.forEachIndexed { i, entry ->
                val shown = if (isMetric) entry.weightKg else entry.weightKg * 2.20462
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (entry.isYou) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.width(28.dp))
                    Text(entry.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Text(
                        "${if (shown % 1.0 == 0.0) shown.toInt().toString() else "%.1f".format(shown)} ${if (isMetric) "kg" else "lb"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (entry.isYou) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseDetailSheet(
    viewModel: ExerciseViewModel,
    exercise: Exercise,
    group: ExerciseGroup?,
    onAdd: ((Exercise) -> Unit)?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // varianta aleasa (echipamentul); pentru exercitii fara grup ramane cel primit
    var current by remember(exercise.id) { mutableStateOf(exercise) }
    val variants by produceState(emptyList<Pair<Exercise, String>>(), group) {
        value = if (group == null) emptyList() else withContext(Dispatchers.IO) {
            val byId = ExerciseCatalog.exercises(context).associateBy { it.id }
            group.variants.mapNotNull { (id, label) -> byId[id]?.let { it to label } }
        }
    }
    var detail by remember(current.id) { mutableStateOf<ExerciseDto?>(null) }
    var loaded by remember(current.id) { mutableStateOf(false) }
    LaunchedEffect(current.id) {
        detail = withContext(Dispatchers.IO) { ExerciseCatalog.detail(context, current.id) }
        loaded = true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            ExerciseAnimation(
                url = current.gifUrl,
                contentDescription = current.name,
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(28.dp))
            )
            Spacer(Modifier.height(20.dp))
            Text(group?.name ?: current.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            if (group != null) {
                Text(current.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.height(12.dp))

            if (variants.size > 1) {
                Text("EQUIPMENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    variants.forEach { (variant, label) ->
                        val selected = variant.id == current.id
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .clip(CircleShape)
                                .then(
                                    if (selected) Modifier.background(EmberGradient)
                                    else Modifier.background(MaterialTheme.colorScheme.surface)
                                )
                                .clickable { current = variant }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            val d = detail
            val tags = buildList {
                add(current.muscleLabel())
                d?.equipments?.forEach { add(it.replaceFirstChar { c -> c.uppercase() }) }
                d?.exerciseType?.let { add(it.replaceFirstChar { c -> c.uppercase() }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                tags.forEachIndexed { i, tag ->
                    Text(
                        tag,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (i == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (i == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            val progress by remember(current.id) { viewModel.progressFor(current.id) }.collectAsState(initial = emptyList())
            val isMetric by viewModel.isMetric.collectAsState()
            ProgressChart(progress, isMetric)

            Spacer(Modifier.height(28.dp))
            val board by produceState<List<ExerciseViewModel.BoardEntry>?>(null, current.id) {
                value = viewModel.leaderboard(current.id)
            }
            FriendsBoard(board, isMetric)

            Spacer(Modifier.height(28.dp))
            when {
                !loaded -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                d?.instructions.isNullOrEmpty() -> Text(
                    "No instructions for this exercise yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                else -> {
                    Text("How to do it", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(12.dp))
                    d!!.instructions!!.forEachIndexed { index, step ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Box(
                                Modifier.size(28.dp).clip(CircleShape).background(EmberGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                step,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f).padding(top = 3.dp)
                            )
                        }
                    }
                }
            }

            if (onAdd != null) {
                Spacer(Modifier.height(24.dp))
                GradientButton(
                    text = "Add exercise",
                    onClick = { onAdd(current) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
