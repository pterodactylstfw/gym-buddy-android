package com.pterodactylstfw.gymbuddy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pterodactylstfw.gymbuddy.data.Exercise
import com.pterodactylstfw.gymbuddy.data.Routine
import com.pterodactylstfw.gymbuddy.data.RoutineExercise
import com.pterodactylstfw.gymbuddy.data.dao.ExerciseDao
import com.pterodactylstfw.gymbuddy.data.dao.RoutineDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.pterodactylstfw.gymbuddy.data.AuthManager

class RoutinesViewModel(
    private val routineDao: RoutineDao,
    private val exerciseDao: ExerciseDao
) : ViewModel() {

    val allRoutines: StateFlow<List<Routine>> = AuthManager.currentUserIdFlow().flatMapLatest { userId ->
        routineDao.getAllRoutines(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createRoutine(name: String, description: String = "") {
        viewModelScope.launch {
            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
            routineDao.insertRoutine(Routine(userId = currentUserId, name = name, description = description))
        }
    }

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            routineDao.deleteRoutine(routine)
        }
    }

    fun getRoutine(routineId: Int): Flow<Routine?> = routineDao.getRoutineById(routineId)

    fun getExercisesForRoutine(routineId: Int): Flow<List<Exercise>> {
        return routineDao.getExercisesForRoutine(routineId).flatMapLatest { routineExercises ->
            val ids = routineExercises.map { it.exerciseId }
            if (ids.isEmpty()) flowOf(emptyList())
            else exerciseDao.getExercisesByIds(ids)
        }
    }

    fun addExerciseToRoutine(routineId: Int, exercise: Exercise) {
        viewModelScope.launch {
            val maxOrder = routineDao.getMaxOrderForRoutine(routineId) ?: 0
            routineDao.insertRoutineExercise(
                RoutineExercise(
                    routineId = routineId,
                    exerciseId = exercise.id,
                    order = maxOrder + 1
                )
            )
        }
    }

    fun removeExerciseFromRoutine(routineId: Int, exerciseId: String) {
        viewModelScope.launch {
            routineDao.deleteExerciseFromRoutine(routineId, exerciseId)
        }
    }
}

class RoutinesViewModelFactory(
    private val routineDao: RoutineDao,
    private val exerciseDao: ExerciseDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutinesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoutinesViewModel(routineDao, exerciseDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
