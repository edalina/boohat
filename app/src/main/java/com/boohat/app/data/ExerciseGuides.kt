package com.boohat.app.data

import com.boohat.app.data.guides.armsGuides
import com.boohat.app.data.guides.backGuides
import com.boohat.app.data.guides.chestGuides
import com.boohat.app.data.guides.coreGuides
import com.boohat.app.data.guides.legsGuides
import com.boohat.app.data.guides.shouldersGuides

/** How to do an exercise: short enough to read between sets. */
data class ExerciseGuide(
    val setUp: String,
    val steps: List<String>,
    val mistakes: List<Mistake>,
    val breathing: String,
) {
    data class Mistake(val problem: String, val fix: String)
}

/** Guides written for Boohat, found by the built-in exercise's name (see [DefaultExercises]). */
object ExerciseGuides {
    const val SAFETY_NOTE = "Stop if something hurts. If you're new to this, ask someone experienced to check your form."

    val byName: Map<String, ExerciseGuide> =
        chestGuides + backGuides + shouldersGuides + armsGuides + legsGuides + coreGuides

    fun of(exerciseName: String): ExerciseGuide? = byName[exerciseName]
}
