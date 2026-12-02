package com.pterodactylstfw.gymbuddy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.dao.ExerciseDao
import android.content.Context
import android.util.Log
import com.pterodactylstfw.gymbuddy.data.ExerciseCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExerciseViewModel(private val exerciseDao: ExerciseDao, private val appContext: Context) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(listOf("All"))
    val categories = _categories.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    // Citim mereu baza de date locala
    private val localExercises: Flow<List<Exercise>> = exerciseDao.getAllExercises()

    // Combinam datele locale cu filtrele UI
    val exercises: StateFlow<List<Exercise>> = combine(
        _searchQuery,
        localExercises,
        _selectedCategory
    ) { text, all, category ->
        var filtered = all

        // Filtrare dupa categorie
        if (!category.isNullOrBlank() && category != "All") {
            filtered = filtered.filter { exercise ->
                val searchStr = category.lowercase()
                val bodyPart = exercise.bodyPart.lowercase()
                val target = exercise.targetMuscle.lowercase()
                val name = exercise.name.lowercase()

                when (searchStr) {
                    "core" -> bodyPart.contains("waist") || bodyPart.contains("core") || name.contains("abs") || target.contains("abs") || name.contains("crunch") || name.contains("plank")
                    "arms" -> bodyPart.contains("arm") || name.contains("curl") || name.contains("tricep") || name.contains("bicep")
                    "legs" -> bodyPart.contains("leg") || bodyPart.contains("calv") || bodyPart.contains("thigh") || bodyPart.contains("glute") || name.contains("squat") || name.contains("lunge") || target.contains("quad") || target.contains("hamstring")
                    "chest" -> bodyPart.contains("chest") || target.contains("pectoral") || name.contains("press") || name.contains("fly") || name.contains("push-up")
                    "back" -> bodyPart.contains("back") || target.contains("lat") || target.contains("spine") || name.contains("row") || name.contains("pull")
                    "shoulders" -> bodyPart.contains("shoulder") || target.contains("deltoid") || name.contains("raise")
                    "cardio" -> bodyPart.contains("cardio") || name.contains("run") || name.contains("jump") || name.contains("step")
                    else -> bodyPart.contains(searchStr) || target.contains(searchStr) || name.contains(searchStr)
                }
            }
        }

        // Filtrare dupa text
        if (text.isNotBlank()) {
            filtered = filtered.filter { it.name.contains(text, ignoreCase = true) }
        }

        filtered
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

class ExerciseViewModelFactory(private val exerciseDao: ExerciseDao, private val appContext: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExerciseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExerciseViewModel(exerciseDao, appContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}