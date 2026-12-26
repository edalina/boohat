package com.boohat.app.data.guides

import com.boohat.app.data.ExerciseGuide

/** Short form for the guide lists in this folder. Mistakes are "problem" to "fix". */
internal fun guide(setUp: String, steps: List<String>, mistakes: List<Pair<String, String>>, breathing: String) =
    ExerciseGuide(setUp, steps, mistakes.map { (problem, fix) -> ExerciseGuide.Mistake(problem, fix) }, breathing)
