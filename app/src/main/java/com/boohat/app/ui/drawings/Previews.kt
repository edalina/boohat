package com.boohat.app.ui.drawings

/** By built-in exercise name. Each drawing is only prepared when it's shown. */
internal val previews: Map<String, () -> ExerciseDrawing> = mapOf<String, () -> ExerciseDrawing>(
    "Push-up" to { PushUpDrawing },
    "Lat Pulldown" to { LatPulldownDrawing },
    "Back Squat (Barbell)" to { BackSquatDrawing },
) + chestSideDrawings + shoulderSideDrawings + backSideDrawings + armSideDrawings + legSideDrawings + coreSideDrawings + frontDrawings

/** The preview for a built-in exercise, if there is one. */
internal fun drawingFor(exerciseName: String): ExerciseDrawing? = previews[exerciseName]?.invoke()
