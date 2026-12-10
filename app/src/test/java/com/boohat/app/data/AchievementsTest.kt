package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementsTest {

    private fun s(weight: Double?, reps: Int) = LoggedSet(weight, reps)
    private fun kinds(records: List<PersonalRecord>) = records.map { it.kind }.toSet()

    @Test
    fun firstTimeDoingAnExerciseSetsNoRecords() {
        assertTrue(Achievements.records(listOf(s(100.0, 5)), emptyList(), tracksWeight = true).isEmpty())
    }

    @Test
    fun heavierWeightIsANewHeaviestAndOneRepMax() {
        val records = Achievements.records(
            current = listOf(s(85.0, 5)),
            previous = listOf(listOf(s(80.0, 5), s(80.0, 5))),
            tracksWeight = true,
        )
        assertEquals(setOf(RecordKind.HEAVIEST, RecordKind.BEST_1RM), kinds(records))
        assertEquals(85.0, records.first { it.kind == RecordKind.HEAVIEST }.value, 1e-9)
    }

    @Test
    fun moreRepsAtTheSameWeightIsABetterOneRepMaxButNotHeavier() {
        val records = Achievements.records(
            current = listOf(s(80.0, 8)),
            previous = listOf(listOf(s(80.0, 6))),
            tracksWeight = true,
        )
        assertEquals(setOf(RecordKind.BEST_1RM, RecordKind.BEST_VOLUME), kinds(records))
        assertEquals(80.0 * (1 + 8 / 30.0), records.first { it.kind == RecordKind.BEST_1RM }.value, 1e-9)
    }

    @Test
    fun moreSetsIsABestVolumeOnly() {
        val records = Achievements.records(
            current = listOf(s(60.0, 10), s(60.0, 10), s(60.0, 10)),
            previous = listOf(listOf(s(60.0, 10), s(60.0, 10))),
            tracksWeight = true,
        )
        assertEquals(setOf(RecordKind.BEST_VOLUME), kinds(records))
        assertEquals(1800.0, records.single().value, 1e-9)
    }

    @Test
    fun matchingAnOldBestIsNotARecord() {
        val records = Achievements.records(
            current = listOf(s(80.0, 5)),
            previous = listOf(listOf(s(80.0, 5)), listOf(s(70.0, 5))),
            tracksWeight = true,
        )
        assertTrue(records.isEmpty())
    }

    @Test
    fun recordsAreAgainstEverySessionNotJustTheLast() {
        val records = Achievements.records(
            current = listOf(s(90.0, 2)),
            previous = listOf(listOf(s(100.0, 1)), listOf(s(85.0, 3))),
            tracksWeight = true,
        )
        assertTrue(records.isEmpty())
    }

    @Test
    fun repsOnlyExercisesTrackMostReps() {
        val records = Achievements.records(
            current = listOf(s(null, 25), s(null, 20)),
            previous = listOf(listOf(s(null, 22))),
            tracksWeight = false,
        )
        assertEquals(listOf(PersonalRecord(RecordKind.MOST_REPS, 25.0)), records)
    }

    @Test
    fun singleRepOneRepMaxIsTheWeight() {
        assertEquals(100.0, Achievements.estimatedOneRepMax(100.0, 1), 1e-9)
        assertEquals(120.0, Achievements.estimatedOneRepMax(100.0, 6), 1e-9)
    }
}
