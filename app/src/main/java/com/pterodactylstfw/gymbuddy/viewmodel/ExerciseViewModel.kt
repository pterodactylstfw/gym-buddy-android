package com.pterodactylstfw.gymbuddy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.dao.ExerciseDao
import com.pterodactylstfw.gymbuddy.data.dao.WorkoutDao
import com.pterodactylstfw.gymbuddy.data.AuthManager
import com.pterodactylstfw.gymbuddy.data.ExerciseGroups
import com.pterodactylstfw.gymbuddy.data.UserPreferences
import com.pterodactylstfw.gymbuddy.data.SocialRepository
import kotlinx.coroutines.withContext
import com.pterodactylstfw.gymbuddy.data.dao.ProgressPoint
import android.content.Context
import android.util.Log
import com.pterodactylstfw.gymbuddy.data.ExerciseCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ExerciseViewModel(
    private val exerciseDao: ExerciseDao,
    private val workoutDao: WorkoutDao,
    private val appContext: Context
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(listOf("All"))
    val categories = _categories.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    // Citim mereu baza de date locala
    private val localExercises: Flow<List<Exercise>> = exerciseDao.getAllExercises()

    // Combinam datele locale cu filtrele UI
    val isMetric: StateFlow<Boolean> = UserPreferences(appContext).unitSystemMetricFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun progressFor(exerciseId: String): Flow<List<ProgressPoint>> = AuthManager.currentUserIdFlow()
        .flatMapLatest { workoutDao.getProgress(exerciseId, it, System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000) }

    data class BoardEntry(val name: String, val weightKg: Double, val isYou: Boolean)

    /** Tu + prietenii pe care ii urmaresti, dupa cea mai mare greutate la exercitiu. */
    suspend fun leaderboard(exerciseId: String): List<BoardEntry> = withContext(Dispatchers.IO) {
        val social = SocialRepository()
        val uid = social.getCurrentUserId() ?: return@withContext emptyList()
        val mine = workoutDao.getBestWeight(exerciseId, uid)
        // publicam si recordurile din antrenamentele vechi, de dinainte de aceasta functie
        mine?.let { social.saveBests(mapOf(exerciseId to it)) }
        val friends = social.getFriendsBests(exerciseId).map { (p, w) -> BoardEntry(p.name.ifBlank { p.username }, w, false) }
        (friends + listOfNotNull(mine?.let { BoardEntry("You", it, true) })).sortedByDescending { it.weightKg }
    }

    // exercitiul -> in cate antrenamente l-a facut userul curent
    private val usage: Flow<Map<String, Int>> = AuthManager.currentUserIdFlow()
        .flatMapLatest { workoutDao.getExerciseUsage(it) }
        .map { list -> list.associate { it.exerciseId to it.sessions } }

    val exercises: StateFlow<List<Exercise>> = combine(
        _searchQuery,
        localExercises,
        _selectedCategory,
        usage
    ) { text, all, category, used ->
        var filtered = all

        // Filtrare dupa categorie
        if (!category.isNullOrBlank() && category != "All") {
            // bodyPart vine deja normalizat din ExerciseCatalog (Chest, Back, Legs...)
            filtered = filtered.filter { it.bodyPart.equals(category, ignoreCase = true) }
        }

        // Filtrare dupa text
        if (text.isNotBlank()) {
            filtered = filtered.filter { it.name.contains(text, ignoreCase = true) }
        }

        sortForLibrary(filtered, used)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        fetchCategories()
        seedExercisesFromAssets()
    }


    // Populam Room din catalogul inclus in aplicatie (inlocuieste vechile ID-uri din API, daca exista)
    private fun seedExercisesFromAssets() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val bundled = ExerciseCatalog.exercises(appContext)
                if (exerciseDao.getExerciseNameById(bundled.first().id) == null) {
                    exerciseDao.clearExercises()
                    exerciseDao.insertExercises(bundled)
                }
            } catch (e: Exception) {
                Log.e("ExerciseViewModel", "Could not load bundled exercise catalog", e)
            }
        }
    }

    /**
     * Ordinea din Library: intai ce a facut userul (cel mai des primul), apoi miscarile principale
     * (ExerciseGroups, in ordinea din lista), apoi restul alfabetic. Variantele unei miscari raman
     * una langa alta, cu cea folosita cel mai des prima (ea devine poza cardului).
     */
    private fun sortForLibrary(list: List<Exercise>, used: Map<String, Int>): List<Exercise> {
        val groupIndex = ExerciseGroups.all.withIndex().associate { (i, g) -> g.name to i }
        return list.sortedWith(
            compareBy<Exercise>(
                { e ->
                    val g = ExerciseGroups.groupOf(e.id)
                    val groupUse = g?.variants?.sumOf { used[it.first] ?: 0 } ?: (used[e.id] ?: 0)
                    when {
                        groupUse > 0 -> 0
                        g != null -> 1
                        else -> 2
                    }
                },
                { e ->
                    val g = ExerciseGroups.groupOf(e.id)
                    -(g?.variants?.sumOf { used[it.first] ?: 0 } ?: (used[e.id] ?: 0))
                },
                { e -> ExerciseGroups.groupOf(e.id)?.let { groupIndex[it.name] } ?: Int.MAX_VALUE },
                { e -> -(used[e.id] ?: 0) },
                { e -> ExerciseGroups.groupOf(e.id)?.variants?.indexOfFirst { it.first == e.id } ?: 0 },
                { e -> e.name }
            )
        )
    }

    private fun fetchCategories() {
        _categories.value = listOf("All", "Chest", "Back", "Legs", "Shoulders", "Arms", "Core", "Cardio")
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String?) {
        _selectedCategory.value = if (category == "All") null else category
    }
}

class ExerciseViewModelFactory(
    private val exerciseDao: ExerciseDao,
    private val workoutDao: WorkoutDao,
    private val appContext: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExerciseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExerciseViewModel(exerciseDao, workoutDao, appContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}