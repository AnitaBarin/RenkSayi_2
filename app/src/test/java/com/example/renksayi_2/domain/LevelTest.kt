package com.example.renksayi_2.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LevelTest {

    @Test
    fun gridSizeIsTwiceTheLevel() {
        assertEquals(listOf(2, 4, 6, 8, 10, 12), Level.entries.map { it.gridSize })
        assertEquals(listOf(4, 16, 36, 64, 100, 144), Level.entries.map { it.cellCount })
    }

    @Test
    fun fromNumber() {
        for (s in 1..6) assertEquals(s, Level.fromNumber(s).number)
        for (s in listOf(0, 7, -1)) {
            assertThrows(IllegalArgumentException::class.java) { Level.fromNumber(s) }
        }
    }
}
