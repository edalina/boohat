package com.boohat.app.data

import com.boohat.app.ui.drawings.previews
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseGuidesTest {
    private val builtIn = DefaultExercises.all.map { it.first }

    @Test
    fun everyBuiltInExerciseHasAGuideAndAPreview() {
        assertEquals(builtIn.sorted(), ExerciseGuides.byName.keys.sorted())
        assertEquals(builtIn.sorted(), previews.keys.sorted())
    }

    @Test
    fun guidesAreCompleteAndShort() {
        ExerciseGuides.byName.forEach { (name, guide) ->
            assertTrue(name, guide.setUp.isNotBlank() && guide.breathing.isNotBlank())
            assertTrue(name, guide.steps.size in 3..5)
            assertTrue(name, guide.mistakes.size in 2..3)
        }
    }

    @Test
    fun customExercisesHaveNoGuide() = assertNull(ExerciseGuides.of("My Own Exercise"))
}
