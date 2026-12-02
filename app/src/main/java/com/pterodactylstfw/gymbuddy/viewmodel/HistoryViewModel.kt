package com.pterodactylstfw.gymbuddy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import com.pterodactylstfw.gymbuddy.data.dao.WorkoutDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import com.pterodactylstfw.gymbuddy.data.AuthManager

class HistoryViewModel(private val workoutDao: WorkoutDao) : ViewModel() {
    val workoutHistory = AuthManager.currentUserIdFlow().flatMapLatest { userId ->
        workoutDao.getAllWorkouts(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summaries = AuthManager.currentUserIdFlow().flatMapLatest { userId ->
        workoutDao.getWorkoutSummaries(userId).map { list -> list.associateBy { it.workoutId } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}

class HistoryViewModelFactory(private val workoutDao: WorkoutDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistoryViewModel(workoutDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}