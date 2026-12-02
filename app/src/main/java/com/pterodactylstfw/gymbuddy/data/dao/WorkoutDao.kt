package com.pterodactylstfw.gymbuddy.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pterodactylstfw.gymbuddy.data.Workout
import com.pterodactylstfw.gymbuddy.data.WorkoutSet
import kotlinx.coroutines.flow.Flow

data class MuscleSetCount(
    val bodyPart: String,
    val setCount: Int
)

data class ProgressPoint(
    val date: Long,
    val weight: Double
)

data class ExerciseUsage(
    val exerciseId: String,
    val sessions: Int
)

// rezumatul unui antrenament pentru cardurile din istoric
data class WorkoutSummary(
    val workoutId: Int,
    val exercises: Int,
    val sets: Int,
    val volume: Double
)

@Dao
interface WorkoutDao {
    @Query("SELECT ws.workoutId AS workoutId, COUNT(DISTINCT ws.exerciseId) AS exercises, SUM(CASE WHEN ws.isCompleted = 1 THEN 1 ELSE 0 END) AS sets, COALESCE(SUM(CASE WHEN ws.isCompleted = 1 THEN ws.weight * ws.reps ELSE 0 END), 0) AS volume FROM workout_sets ws INNER JOIN workouts w ON ws.workoutId = w.id WHERE w.userId = :userId GROUP BY ws.workoutId")
    fun getWorkoutSummaries(userId: String): Flow<List<WorkoutSummary>>

    // in cate antrenamente a aparut fiecare exercitiu (pentru ordonarea din Library)
    @Query("SELECT ws.exerciseId AS exerciseId, COUNT(DISTINCT ws.workoutId) AS sessions FROM workout_sets ws INNER JOIN workouts w ON ws.workoutId = w.id WHERE w.userId = :userId GROUP BY ws.exerciseId")
    fun getExerciseUsage(userId: String): Flow<List<ExerciseUsage>>

    // cea mai mare greutate ridicata vreodata la un exercitiu (PR), optional ignorand un antrenament
    @Query("SELECT MAX(ws.weight) FROM workout_sets ws INNER JOIN workouts w ON ws.workoutId = w.id WHERE ws.exerciseId = :exerciseId AND ws.isCompleted = 1 AND w.userId = :userId AND w.id != :excludeWorkoutId")
    suspend fun getBestWeight(exerciseId: String, userId: String, excludeWorkoutId: Int = -1): Double?

    // greutatea maxima pe fiecare antrenament, pentru graficul de progres
    @Query("SELECT w.date AS date, MAX(ws.weight) AS weight FROM workout_sets ws INNER JOIN workouts w ON ws.workoutId = w.id WHERE ws.exerciseId = :exerciseId AND ws.isCompleted = 1 AND w.userId = :userId AND w.date >= :since GROUP BY w.id ORDER BY w.date ASC")
    fun getProgress(exerciseId: String, userId: String, since: Long): Flow<List<ProgressPoint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: Workout): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(workoutSet: WorkoutSet)

    @Query("SELECT * FROM workouts WHERE userId = :userId ORDER BY date DESC")
    fun getAllWorkouts(userId: String): Flow<List<Workout>>

    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId")
    fun getSetsforWorkout(workoutId: Int): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workouts WHERE id = :workoutId")
    suspend fun getWorkoutById(workoutId: Int): Workout?

    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId")
    suspend fun getSetsForWorkoutSync(workoutId: Int): List<WorkoutSet>

    // În WorkoutDao.kt
    @Query("SELECT COUNT(*) FROM workouts WHERE userId = :userId")
    fun getWorkoutsCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT (date / 86400000)) FROM workouts WHERE date >= :startOfWeek AND userId = :userId")
    fun getDistinctWorkoutDaysInRange(startOfWeek: Long, userId: String): Flow<Int>

    @Query("SELECT SUM(ws.weight * ws.reps) FROM workout_sets ws INNER JOIN workouts w ON ws.workoutId = w.id WHERE ws.isCompleted = 1 AND w.userId = :userId")
    fun getTotalVolume(userId: String): Flow<Double?>

    @Query("SELECT MAX(ws.weight) FROM workout_sets ws INNER JOIN workouts w ON ws.workoutId = w.id WHERE ws.isCompleted = 1 AND w.userId = :userId")
    fun getMaxWeightLifted(userId: String): Flow<Double?>

    @Query("SELECT SUM(durationMinutes) FROM workouts WHERE userId = :userId")
    fun getTotalDuration(userId: String): Flow<Int?>

    @Query("SELECT e.bodyPart, COUNT(ws.id) as setCount FROM workout_sets ws INNER JOIN exercises e ON ws.exerciseId = e.id INNER JOIN workouts w ON ws.workoutId = w.id WHERE ws.isCompleted = 1 AND w.userId = :userId GROUP BY e.bodyPart ORDER BY setCount DESC")
    fun getMuscleSetCounts(userId: String): Flow<List<MuscleSetCount>>

    @Query("DELETE FROM workouts")
    suspend fun clearWorkouts()

    @Query("DELETE FROM workout_sets")
    suspend fun clearWorkoutSets()

    @Query("DELETE FROM workout_sets WHERE workoutId IN (SELECT id FROM workouts WHERE userId = :userId)")
    suspend fun deleteWorkoutSetsForUser(userId: String)

    @Query("DELETE FROM workouts WHERE userId = :userId")
    suspend fun deleteWorkoutsForUser(userId: String)
    
    @Query("UPDATE workouts SET userId = :newUserId WHERE userId = ''")
    suspend fun assignOrphanWorkouts(newUserId: String)

    @Query("""
        SELECT ws.* FROM workout_sets ws 
        INNER JOIN workouts w ON ws.workoutId = w.id 
        WHERE ws.exerciseId = :exerciseId AND w.id = (
            SELECT workoutId FROM workout_sets 
            INNER JOIN workouts ON workout_sets.workoutId = workouts.id 
            WHERE exerciseId = :exerciseId 
            ORDER BY date DESC LIMIT 1
        )
        ORDER BY ws.setNumber ASC
    """)
    suspend fun getLastWorkoutSetsForExercise(exerciseId: String): List<WorkoutSet>
}