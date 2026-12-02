package com.pterodactylstfw.gymbuddy.data

import android.content.Context
import com.pterodactylstfw.gymbuddy.data.dto.ExerciseDto
import org.json.JSONArray
import org.json.JSONObject

// Catalogul de exercitii vine din assets/exercises.json (free-exercise-db, domeniu public), fara API extern
object ExerciseCatalog {
    // shortcut: images are served from the free-exercise-db GitHub repo; host them yourself if that ever becomes unreliable
    private const val IMAGE_BASE = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/"

    @Volatile private var cache: List<JSONObject>? = null

    private fun load(context: Context): List<JSONObject> = cache ?: synchronized(this) {
        cache ?: context.assets.open("exercises.json").bufferedReader().use { reader ->
            val array = JSONArray(reader.readText())
            List(array.length()) { array.getJSONObject(it) }
        }.also { cache = it }
    }

    fun exercises(context: Context): List<Exercise> = load(context).map { json ->
        val primary = json.strings("primaryMuscles").firstOrNull().orEmpty()
        Exercise(
            id = json.getString("id"),
            name = json.getString("name"),
            bodyPart = bodyPartFor(primary, json.optString("category")),
            targetMuscle = primary.ifEmpty { "Unknown" }.replaceFirstChar { it.uppercase() },
            gifUrl = json.strings("images").firstOrNull()?.let { IMAGE_BASE + it }.orEmpty()
        )
    }

    fun detail(context: Context, exerciseId: String): ExerciseDto? =
        load(context).firstOrNull { it.getString("id") == exerciseId }?.let { json ->
            ExerciseDto(
                exerciseId = exerciseId,
                name = json.getString("name"),
                imageUrl = json.strings("images").firstOrNull()?.let { IMAGE_BASE + it }.orEmpty(),
                targetMuscles = json.strings("primaryMuscles"),
                bodyParts = null,
                equipments = json.optString("equipment").takeIf { it.isNotBlank() && it != "null" }?.let { listOf(it) },
                exerciseType = json.optString("category").takeIf { it.isNotBlank() },
                instructions = json.strings("instructions")
            )
        }

    // Mapam muschiul principal pe categoriile din UI (Chest, Back, Legs, Shoulders, Arms, Core, Cardio)
    private fun bodyPartFor(primaryMuscle: String, category: String): String = when {
        category == "cardio" -> "Cardio"
        primaryMuscle == "chest" -> "Chest"
        primaryMuscle in setOf("lats", "middle back", "lower back", "traps") -> "Back"
        primaryMuscle in setOf("quadriceps", "hamstrings", "calves", "glutes", "adductors", "abductors") -> "Legs"
        primaryMuscle in setOf("shoulders", "neck") -> "Shoulders"
        primaryMuscle in setOf("biceps", "triceps", "forearms") -> "Arms"
        primaryMuscle == "abdominals" -> "Core"
        else -> "Unknown"
    }

    private fun JSONObject.strings(key: String): List<String> {
        val array = optJSONArray(key) ?: return emptyList()
        return List(array.length()) { array.getString(it) }
    }
}
