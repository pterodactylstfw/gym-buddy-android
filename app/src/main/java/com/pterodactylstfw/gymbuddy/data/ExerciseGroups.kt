package com.pterodactylstfw.gymbuddy.data

/**
 * Grupuri facute de mana: o miscare de baza + variantele ei pe echipament (id-uri din free-exercise-db).
 * Adauga aici o miscare noua daca vrei sa apara ca un singur card in Library.
 */
data class ExerciseGroup(val name: String, val variants: List<Pair<String, String>>) // (exerciseId, eticheta)

object ExerciseGroups {
    val all = listOf(
        ExerciseGroup("Bench Press", listOf("Barbell_Bench_Press_-_Medium_Grip" to "Barbell", "Dumbbell_Bench_Press" to "Dumbbell", "Smith_Machine_Bench_Press" to "Smith", "Machine_Bench_Press" to "Machine", "Cable_Chest_Press" to "Cable", "Bench_Press_-_With_Bands" to "Bands")),
        ExerciseGroup("Incline Bench Press", listOf("Barbell_Incline_Bench_Press_-_Medium_Grip" to "Barbell", "Incline_Dumbbell_Press" to "Dumbbell", "Smith_Machine_Incline_Bench_Press" to "Smith", "Leverage_Incline_Chest_Press" to "Machine", "Incline_Cable_Chest_Press" to "Cable")),
        ExerciseGroup("Decline Bench Press", listOf("Decline_Barbell_Bench_Press" to "Barbell", "Decline_Dumbbell_Bench_Press" to "Dumbbell", "Smith_Machine_Decline_Press" to "Smith", "Leverage_Decline_Chest_Press" to "Machine")),
        ExerciseGroup("Close-Grip Bench Press", listOf("Close-Grip_Barbell_Bench_Press" to "Barbell", "Close-Grip_Dumbbell_Press" to "Dumbbell", "Smith_Machine_Close-Grip_Bench_Press" to "Smith", "Close-Grip_EZ-Bar_Press" to "EZ bar")),
        ExerciseGroup("Chest Fly", listOf("Dumbbell_Flyes" to "Dumbbell", "Flat_Bench_Cable_Flyes" to "Cable", "Butterfly" to "Machine")),
        ExerciseGroup("Incline Fly", listOf("Incline_Dumbbell_Flyes" to "Dumbbell", "Incline_Cable_Flye" to "Cable")),
        ExerciseGroup("Pullover", listOf("Bent-Arm_Dumbbell_Pullover" to "Dumbbell", "Bent-Arm_Barbell_Pullover" to "Barbell")),
        ExerciseGroup("Push-Up", listOf("Pushups" to "Standard", "Push-Up_Wide" to "Wide", "Push-Ups_-_Close_Triceps_Position" to "Close", "Push-Ups_With_Feet_Elevated" to "Decline", "Incline_Push-Up" to "Incline")),
        ExerciseGroup("Dips", listOf("Dips_-_Chest_Version" to "Chest", "Dips_-_Triceps_Version" to "Triceps", "Bench_Dips" to "Bench", "Dip_Machine" to "Machine")),
        ExerciseGroup("Shoulder Press", listOf("Barbell_Shoulder_Press" to "Barbell", "Dumbbell_Shoulder_Press" to "Dumbbell", "Machine_Shoulder_Military_Press" to "Machine", "Smith_Machine_Overhead_Shoulder_Press" to "Smith", "Cable_Shoulder_Press" to "Cable", "Two-Arm_Kettlebell_Military_Press" to "Kettlebell", "Shoulder_Press_-_With_Bands" to "Bands")),
        ExerciseGroup("Military Press", listOf("Standing_Military_Press" to "Standing", "Seated_Barbell_Military_Press" to "Seated")),
        ExerciseGroup("Arnold Press", listOf("Arnold_Dumbbell_Press" to "Dumbbell", "Kettlebell_Arnold_Press" to "Kettlebell")),
        ExerciseGroup("Lateral Raise", listOf("Side_Lateral_Raise" to "Dumbbell", "Seated_Side_Lateral_Raise" to "Seated", "Cable_Seated_Lateral_Raise" to "Cable", "Lateral_Raise_-_With_Bands" to "Bands")),
        ExerciseGroup("Rear Delt Fly", listOf("Reverse_Flyes" to "Dumbbell", "Cable_Rear_Delt_Fly" to "Cable", "Reverse_Machine_Flyes" to "Machine", "Back_Flyes_-_With_Bands" to "Bands")),
        ExerciseGroup("Upright Row", listOf("Upright_Barbell_Row" to "Barbell", "Standing_Dumbbell_Upright_Row" to "Dumbbell", "Upright_Cable_Row" to "Cable", "Smith_Machine_Upright_Row" to "Smith", "Upright_Row_-_With_Bands" to "Bands")),
        ExerciseGroup("Shrug", listOf("Barbell_Shrug" to "Barbell", "Dumbbell_Shrug" to "Dumbbell", "Cable_Shrugs" to "Cable", "Leverage_Shrug" to "Machine", "Smith_Machine_Behind_the_Back_Shrug" to "Smith")),
        ExerciseGroup("Squat", listOf("Barbell_Squat" to "Barbell", "Dumbbell_Squat" to "Dumbbell", "Smith_Machine_Squat" to "Smith", "Goblet_Squat" to "Goblet", "Bodyweight_Squat" to "Bodyweight", "Squats_-_With_Bands" to "Bands")),
        ExerciseGroup("Front Squat", listOf("Front_Barbell_Squat" to "Barbell", "Front_Squats_With_Two_Kettlebells" to "Kettlebell")),
        ExerciseGroup("Hack Squat", listOf("Hack_Squat" to "Machine", "Barbell_Hack_Squat" to "Barbell")),
        ExerciseGroup("Leg Press", listOf("Leg_Press" to "Machine", "Narrow_Stance_Leg_Press" to "Narrow", "Smith_Machine_Leg_Press" to "Smith")),
        ExerciseGroup("Lunge", listOf("Barbell_Lunge" to "Barbell", "Dumbbell_Lunges" to "Dumbbell", "Barbell_Walking_Lunge" to "Walking", "Bodyweight_Walking_Lunge" to "Bodyweight", "Dumbbell_Rear_Lunge" to "Reverse")),
        ExerciseGroup("Split Squat", listOf("Split_Squat_with_Dumbbells" to "Dumbbell", "Smith_Single-Leg_Split_Squat" to "Smith", "Suspended_Split_Squat" to "Suspension")),
        ExerciseGroup("Step-Up", listOf("Dumbbell_Step_Ups" to "Dumbbell", "Barbell_Step_Ups" to "Barbell")),
        ExerciseGroup("Deadlift", listOf("Barbell_Deadlift" to "Barbell", "Trap_Bar_Deadlift" to "Trap bar", "Sumo_Deadlift" to "Sumo", "Leverage_Deadlift" to "Machine", "Cable_Deadlifts" to "Cable", "Deadlift_with_Bands" to "Bands")),
        ExerciseGroup("Romanian Deadlift", listOf("Romanian_Deadlift" to "Barbell", "Stiff-Legged_Dumbbell_Deadlift" to "Dumbbell", "Stiff-Legged_Barbell_Deadlift" to "Stiff-leg", "Smith_Machine_Stiff-Legged_Deadlift" to "Smith", "Kettlebell_One-Legged_Deadlift" to "Single-leg")),
        ExerciseGroup("Hip Thrust", listOf("Barbell_Hip_Thrust" to "Barbell", "Barbell_Glute_Bridge" to "Glute bridge", "Smith_Machine_Hip_Raise" to "Smith", "Single_Leg_Glute_Bridge" to "Single-leg")),
        ExerciseGroup("Leg Curl", listOf("Lying_Leg_Curls" to "Lying", "Seated_Leg_Curl" to "Seated", "Standing_Leg_Curl" to "Standing", "Ball_Leg_Curl" to "Ball", "Seated_Band_Hamstring_Curl" to "Bands")),
        ExerciseGroup("Leg Extension", listOf("Leg_Extensions" to "Both legs", "Single-Leg_Leg_Extension" to "Single leg")),
        ExerciseGroup("Calf Raise", listOf("Standing_Calf_Raises" to "Machine", "Seated_Calf_Raise" to "Seated", "Standing_Barbell_Calf_Raise" to "Barbell", "Standing_Dumbbell_Calf_Raise" to "Dumbbell", "Smith_Machine_Calf_Raise" to "Smith", "Calf_Press_On_The_Leg_Press_Machine" to "Leg press", "Calf_Raises_-_With_Bands" to "Bands")),
        ExerciseGroup("Bent-Over Row", listOf("Bent_Over_Barbell_Row" to "Barbell", "Bent_Over_Two-Dumbbell_Row" to "Dumbbell", "Smith_Machine_Bent_Over_Row" to "Smith", "Two-Arm_Kettlebell_Row" to "Kettlebell", "Reverse_Grip_Bent-Over_Rows" to "Underhand")),
        ExerciseGroup("One-Arm Row", listOf("One-Arm_Dumbbell_Row" to "Dumbbell", "One-Arm_Kettlebell_Row" to "Kettlebell", "Seated_One-arm_Cable_Pulley_Rows" to "Cable", "One-Arm_Long_Bar_Row" to "Landmine")),
        ExerciseGroup("Seated Row", listOf("Seated_Cable_Rows" to "Cable", "Leverage_Iso_Row" to "Machine", "Leverage_High_Row" to "High row")),
        ExerciseGroup("T-Bar Row", listOf("T-Bar_Row_with_Handle" to "Barbell", "Lying_T-Bar_Row" to "Machine")),
        ExerciseGroup("Lat Pulldown", listOf("Wide-Grip_Lat_Pulldown" to "Wide", "Close-Grip_Front_Lat_Pulldown" to "Close", "V-Bar_Pulldown" to "V-bar", "Underhand_Cable_Pulldowns" to "Underhand", "One_Arm_Lat_Pulldown" to "Single arm")),
        ExerciseGroup("Pull-Up", listOf("Pullups" to "Standard", "Chin-Up" to "Chin-up", "Wide-Grip_Rear_Pull-Up" to "Wide", "Mixed_Grip_Chin" to "Mixed grip", "Band_Assisted_Pull-Up" to "Assisted")),
        ExerciseGroup("Inverted Row", listOf("Inverted_Row" to "Bar", "Inverted_Row_with_Straps" to "Straps", "Suspended_Row" to "Suspension")),
        ExerciseGroup("Straight-Arm Pulldown", listOf("Straight-Arm_Pulldown" to "Bar", "Rope_Straight-Arm_Pulldown" to "Rope")),
        ExerciseGroup("Back Extension", listOf("Hyperextensions_Back_Extensions" to "Bench", "Hyperextensions_With_No_Hyperextension_Bench" to "No bench", "Weighted_Ball_Hyperextension" to "Ball")),
        ExerciseGroup("Good Morning", listOf("Good_Morning" to "Barbell", "Seated_Good_Mornings" to "Seated", "Band_Good_Morning" to "Bands")),
        ExerciseGroup("Bicep Curl", listOf("Barbell_Curl" to "Barbell", "Dumbbell_Bicep_Curl" to "Dumbbell", "EZ-Bar_Curl" to "EZ bar", "Standing_Biceps_Cable_Curl" to "Cable", "Machine_Bicep_Curl" to "Machine", "Dumbbell_Alternate_Bicep_Curl" to "Alternating")),
        ExerciseGroup("Hammer Curl", listOf("Hammer_Curls" to "Dumbbell", "Cable_Hammer_Curls_-_Rope_Attachment" to "Cable", "Alternate_Hammer_Curl" to "Alternating", "Incline_Hammer_Curls" to "Incline")),
        ExerciseGroup("Preacher Curl", listOf("Preacher_Curl" to "Barbell", "Two-Arm_Dumbbell_Preacher_Curl" to "Dumbbell", "Cable_Preacher_Curl" to "Cable", "Machine_Preacher_Curls" to "Machine", "One_Arm_Dumbbell_Preacher_Curl" to "Single arm")),
        ExerciseGroup("Incline Curl", listOf("Incline_Dumbbell_Curl" to "Both arms", "Alternate_Incline_Dumbbell_Curl" to "Alternating")),
        ExerciseGroup("Concentration Curl", listOf("Concentration_Curls" to "Seated", "Standing_Concentration_Curl" to "Standing")),
        ExerciseGroup("Reverse Curl", listOf("Reverse_Barbell_Curl" to "Barbell", "Standing_Dumbbell_Reverse_Curl" to "Dumbbell", "Reverse_Cable_Curl" to "Cable")),
        ExerciseGroup("Triceps Pushdown", listOf("Triceps_Pushdown" to "Bar", "Triceps_Pushdown_-_Rope_Attachment" to "Rope", "Triceps_Pushdown_-_V-Bar_Attachment" to "V-bar", "Reverse_Grip_Triceps_Pushdown" to "Reverse grip")),
        ExerciseGroup("Skull Crusher", listOf("EZ-Bar_Skullcrusher" to "EZ bar", "Lying_Dumbbell_Tricep_Extension" to "Dumbbell", "Cable_Lying_Triceps_Extension" to "Cable", "Band_Skull_Crusher" to "Bands")),
        ExerciseGroup("Overhead Triceps Extension", listOf("Standing_Overhead_Barbell_Triceps_Extension" to "Barbell", "Standing_Dumbbell_Triceps_Extension" to "Dumbbell", "Cable_Rope_Overhead_Triceps_Extension" to "Cable", "Speed_Band_Overhead_Triceps" to "Bands")),
        ExerciseGroup("Crunch", listOf("Crunches" to "Floor", "Cable_Crunch" to "Cable", "Ab_Crunch_Machine" to "Machine", "Exercise_Ball_Crunch" to "Ball", "Decline_Crunch" to "Decline", "Weighted_Crunches" to "Weighted")),
        ExerciseGroup("Wrist Curl", listOf("Palms-Up_Barbell_Wrist_Curl_Over_A_Bench" to "Barbell", "Palms-Up_Dumbbell_Wrist_Curl_Over_A_Bench" to "Dumbbell", "Cable_Wrist_Curl" to "Cable"))
    )

    private val byExerciseId: Map<String, ExerciseGroup> =
        all.flatMap { g -> g.variants.map { it.first to g } }.toMap()

    fun groupOf(exerciseId: String): ExerciseGroup? = byExerciseId[exerciseId]
}
