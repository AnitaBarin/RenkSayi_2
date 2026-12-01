package com.example.renksayi_2.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * Tüm desen × tüm zorluk (4 × 6 = 24 kombinasyon) için grid invariantları.
 * Her kombinasyon test raporunda ayrı satır olarak görünür, ör. "HELIX d=3 (6x6)".
 */
@RunWith(Parameterized::class)
class GridInvariantsTest(private val pattern: Pattern, private val level: Level) {

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} {1}")
        fun combinations(): List<Array<Any>> =
            Pattern.entries.flatMap { p -> Level.entries.map { l -> arrayOf<Any>(p, l) } }
    }

    private val n = level.gridSize
    private val cellCount = level.cellCount
    private val label = "$pattern d=${level.number} (${n}x$n)"
    private val grid = generateGrid(pattern, level)

    /** 1) 1..N² sayılarının her biri tam bir kez: eksik yok, tekrar yok. */
    @Test
    fun isPermutationOfOneToNSquared() {
        val values = grid.flatMap { it.toList() }
        assertEquals("$label: hücre sayısı", cellCount, values.size)
        assertEquals("$label: tekrar eden değer var", cellCount, values.toSet().size)
        assertEquals("$label: eksik ya da fazla değer", (1..cellCount).toSet(), values.toSet())
    }

    /** 2) N×N boyut, her değer 1..N² aralığında, boş (0) hücre yok. */
    @Test
    fun isFullyFilledNByN() {
        assertEquals("$label: satır sayısı", n, grid.size)
        for (i in 0 until n) {
            assertEquals("$label: satır $i sütun sayısı", n, grid[i].size)
            for (j in 0 until n) {
                val v = grid[i][j]
                assertTrue("$label: ($i,$j)=$v aralık dışı ya da boş", v in 1..cellCount)
            }
        }
    }

    /** 3) Aynı (pattern, d) için art arda çağrılar aynı grid'i, ama ayrı (paylaşılmayan) dizilerle verir. */
    @Test
    fun isDeterministic() {
        val again = generateGrid(pattern, level)
        assertTrue("$label: iki çağrı farklı grid üretti", grid.contentDeepEquals(again))
        assertNotSame("$label: aynı dizi örneği paylaşılıyor", grid, again)
        assertTrue("$label: n ile çağrı farklı grid üretti", grid.contentDeepEquals(generateGrid(pattern, n)))
    }

    /** 4) Her hedef için correctCells değerleri matchesTarget'ı sağlar ve sayıları tam N²/4'tür. */
    @Test
    fun correctCellsAreConsistentForEveryTarget() {
        for (target in TargetRule.TARGETS) {
            val cells = correctCells(grid, target)
            assertEquals("$label hedef $target: doğru hücre sayısı", cellCount / 4, cells.size)
            for ((i, j) in cells) {
                assertTrue("$label hedef $target: ($i,$j)=${grid[i][j]} hedefe uymuyor", matchesTarget(grid[i][j], target))
            }
        }
    }
}
