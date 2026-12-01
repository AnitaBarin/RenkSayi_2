package com.example.renksayi_2.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesTest {

    // ---------- matchesTarget / correctValues / correctCells ----------

    @Test
    fun matchesTargetExamples() {
        assertTrue(matchesTarget(4, 4))
        assertTrue(matchesTarget(8, 4))
        assertFalse(matchesTarget(4, 1))
    }

    @Test
    fun correctValuesLevel5Target3() {
        val expected = listOf(
            3, 7, 11, 15, 19, 23, 27, 31, 35, 39, 43, 47, 51,
            55, 59, 63, 67, 71, 75, 79, 83, 87, 91, 95, 99,
        )
        assertEquals(expected, correctValues(5, 3))
        assertEquals(25, correctValues(5, 3).size)
    }

    @Test
    fun correctCountIsQuarterOfCellsForEveryLevelAndTarget() {
        for (level in Level.entries) for (target in 1..4) {
            val label = "$level hedef $target"
            assertEquals(label, level.cellCount / 4, correctValues(level.number, target).size)
            for (pattern in Pattern.entries) {
                assertEquals("$label $pattern", level.cellCount / 4, correctCells(generateGrid(pattern, level), target).size)
            }
        }
    }

    @Test
    fun correctCellsHoldExactlyTheCorrectValues() {
        for (level in Level.entries) for (pattern in Pattern.entries) for (target in 1..4) {
            val grid = generateGrid(pattern, level)
            val valuesAtCells = correctCells(grid, target).map { (i, j) -> grid[i][j] }.sorted()
            assertEquals("$pattern $level hedef $target", correctValues(level.number, target), valuesAtCells)
        }
    }

    @Test
    fun correctValuesRejectsInvalidInput() {
        assertThrows(IllegalArgumentException::class.java) { correctValues(0, 1) }
        assertThrows(IllegalArgumentException::class.java) { correctValues(7, 1) }
        assertThrows(IllegalArgumentException::class.java) { correctValues(1, 5) }
    }

    // ---------- maxWrong ----------

    @Test
    fun maxWrongIsFourTimesLevelExceptLevel1() {
        assertEquals(20, maxWrong(5))
        assertEquals(listOf(2, 8, 12, 16, 20, 24), (1..6).map { maxWrong(it) })
        assertThrows(IllegalArgumentException::class.java) { maxWrong(0) }
    }

    @Test
    fun everyLevelHasEnoughWrongCellsToExceedMaxWrong() {
        for (level in Level.entries) for (target in 1..4) {
            val wrongCells = level.cellCount - correctValues(level.number, target).size
            assertTrue("$level hedef $target: hak bitimi oluşamaz", wrongCells > maxWrong(level.number))
        }
    }

    @Test
    fun level1LosesOnThirdWrong() {
        assertEquals(GameStatus.IN_PROGRESS, evaluate(1, 0, 2, maxWrong(1), timeUp = false))
        assertEquals(GameStatus.WON, evaluate(1, 1, 2, maxWrong(1), timeUp = false))
        assertEquals(GameStatus.LOST_WRONG, evaluate(1, 0, 3, maxWrong(1), timeUp = false))
    }

    // ---------- evaluate ----------

    private val total = 25            // d=5 için hedef başına doğru hücre
    private val limit = maxWrong(5)   // 20

    @Test
    fun twentyWrongIsStillInProgress() {
        assertEquals(GameStatus.IN_PROGRESS, evaluate(total, 10, 20, limit, timeUp = false))
    }

    @Test
    fun twentyFirstWrongLoses() {
        assertEquals(GameStatus.LOST_WRONG, evaluate(total, 10, 21, limit, timeUp = false))
    }

    @Test
    fun allCorrectMarkedWins() {
        assertEquals(GameStatus.WON, evaluate(total, total, 0, limit, timeUp = false))
        assertEquals(GameStatus.WON, evaluate(total, total, 20, limit, timeUp = false))
    }

    @Test
    fun timeUpWithMissingCellsLosesOnTime() {
        assertEquals(GameStatus.LOST_TIME, evaluate(total, 24, 0, limit, timeUp = true))
    }

    @Test
    fun priorityOrder() {
        // Hak aşımı her şeyden önce gelir.
        assertEquals(GameStatus.LOST_WRONG, evaluate(total, total, 21, limit, timeUp = true))
        // Tümü bulunduysa, süre de dolmuş olsa kazanılır.
        assertEquals(GameStatus.WON, evaluate(total, total, 0, limit, timeUp = true))
    }

    @Test
    fun evaluateRejectsImpossibleCounts() {
        assertThrows(IllegalArgumentException::class.java) { evaluate(total, total + 1, 0, limit, false) }
        assertThrows(IllegalArgumentException::class.java) { evaluate(total, -1, 0, limit, false) }
        assertThrows(IllegalArgumentException::class.java) { evaluate(total, 0, -1, limit, false) }
    }
}
