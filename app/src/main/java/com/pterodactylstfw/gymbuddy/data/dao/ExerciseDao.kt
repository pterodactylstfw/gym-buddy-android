package com.pterodactylstfw.gymbuddy.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pterodactylstfw.gymbuddy.data.Exercise
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<Exercise>)

    @Query("DELETE FROM exercises")
    suspend fun clearExercises()

    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :searchQuery || '%'")
    fun searchExercises(searchQuery: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<Exercise>>

    @Query("SELECT name FROM exercises WHERE id = :exerciseId LIMIT 1")
    suspend fun getExerciseNameById(exerciseId: String): String?

    @Query("SELECT * FROM exercises WHERE id IN (:exerciseIds)")
    fun getExercisesByIds(exerciseIds: List<String>): Flow<List<Exercise>>
}