package com.example.renksayi_2.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetRuleTest {

    @Test
    fun targetsMatchTheirRemainder() {
        assertTrue(matchesTarget(1, 1))
        assertTrue(matchesTarget(5, 1))
        assertTrue(matchesTarget(2, 2))
        assertTrue(matchesTarget(14, 2))
        assertTrue(matchesTarget(3, 3))
        assertTrue(matchesTarget(99, 3))
        assertFalse(matchesTarget(2, 1))
        assertFalse(matchesTarget(3, 2))
    }

    @Test
    fun targetFourMeansRemainderZero() {
        assertEquals(0, TargetRule.remainderFor(4))
        for (value in listOf(4, 8, 16, 100, 144)) assertTrue("$value", matchesTarget(value, 4))
        for (value in listOf(1, 2, 3, 5, 99)) assertFalse("$value", matchesTarget(value, 4))
    }

    @Test
    fun everyValueMatchesExactlyOneTarget() {
        for (value in 1..144) {
            assertEquals("$value", 1, TargetRule.TARGETS.count { matchesTarget(value, it) })
        }
    }

    @Test
    fun invalidTargetIsRejected() {
        for (target in listOf(0, 5, -1)) {
            assertThrows(IllegalArgumentException::class.java) { matchesTarget(1, target) }
            assertThrows(IllegalArgumentException::class.java) { correctCells(emptyArray(), target) }
        }
    }

    @Test
    fun correctCellsOnLinear4x4() {
        val grid = generateGrid(Pattern.LINEAR, 4)
        // LINEAR 4x4'te her satır aynı kalanı taşır: satır 0 → 1,5,9,13 ... satır 3 → 4,8,12,16.
        for (target in 1..4) {
            val row = target - 1
            assertEquals("hedef $target", (0 until 4).map { row to it }.toSet(), correctCells(grid, target))
        }
    }

    @Test
    fun correctCellsOnDiagonal4x4() {
        val grid = parseGrid(
            """
             1   9  10   5
            13   2   6  15
            14   7   3  16
             8  11  12   4
            """,
        )
        assertEquals(setOf(0 to 0, 0 to 1, 0 to 3, 1 to 0), correctCells(grid, 1))  // 1, 9, 5, 13
        assertEquals(setOf(3 to 3, 2 to 3, 3 to 0, 3 to 2), correctCells(grid, 4))  // 4, 16, 8, 12
    }

    @Test
    fun correctCellsOnTwoByTwoHelix() {
        val grid = generateGrid(Pattern.HELIX, 2) // 1 4 / 2 3
        assertEquals(setOf(0 to 0), correctCells(grid, 1))
        assertEquals(setOf(1 to 0), correctCells(grid, 2))
        assertEquals(setOf(1 to 1), correctCells(grid, 3))
        assertEquals(setOf(0 to 1), correctCells(grid, 4))
    }

    @Test
    fun eachTargetHasQuarterOfCellsForEveryLevelAndPattern() {
        for (level in Level.entries) for (pattern in Pattern.entries) {
            val grid = generateGrid(pattern, level)
            val all = mutableSetOf<Pair<Int, Int>>()
            for (target in TargetRule.TARGETS) {
                val cells = correctCells(grid, target)
                assertEquals("$pattern $level hedef $target", level.cellCount / 4, cells.size)
                cells.forEach { (i, j) -> assertTrue(matchesTarget(grid[i][j], target)) }
                all += cells
            }
            assertEquals("$pattern $level: hedefler tüm hücreleri ayrık biçimde kaplamalı", level.cellCount, all.size)
        }
    }
}
