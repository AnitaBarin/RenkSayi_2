package com.example.renksayi_2.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GridGeneratorTest {

    private fun assertGrid(expected: String, pattern: Pattern, n: Int) {
        assertEquals("$pattern ${n}x$n", parseGrid(expected).toRows(), generateGrid(pattern, n).toRows())
    }

    // ---------- 4x4 ----------

    @Test
    fun linear4x4() = assertGrid(
        """
        1  5   9  13
        2  6  10  14
        3  7  11  15
        4  8  12  16
        """, Pattern.LINEAR, 4,
    )

    @Test
    fun reverseLinear4x4() = assertGrid(
        """
        1  8   9  16
        2  7  10  15
        3  6  11  14
        4  5  12  13
        """, Pattern.REVERSE_LINEAR, 4,
    )

    @Test
    fun helix4x4() = assertGrid(
        """
        1  12  11  10
        2  13  16   9
        3  14  15   8
        4   5   6   7
        """, Pattern.HELIX, 4,
    )

    @Test
    fun helix6x6() = assertGrid(
        """
        1  20  19  18  17  16
        2  21  32  31  30  15
        3  22  33  36  29  14
        4  23  34  35  28  13
        5  24  25  26  27  12
        6   7   8   9  10  11
        """, Pattern.HELIX, 6,
    )

    @Test
    fun diagonal4x4() = assertGrid(
        """
         1   9  10   5
        13   2   6  15
        14   7   3  16
         8  11  12   4
        """, Pattern.DIAGONAL, 4,
    )

    // ---------- 10x10 ----------

    @Test
    fun diagonal10x10() = assertGrid(
        """
         1  21  53  77  93  94  80  58  28  11
        37   2  22  54  78  79  57  27  12  45
        65  38   3  23  55  56  26  13  46  71
        85  66  39   4  24  25  14  47  72  89
        97  86  67  40   5  15  48  73  90  99
        98  87  68  41  16   6  49  74  91 100
        88  69  42  17  32  33   7  50  75  92
        70  43  18  31  61  62  34   8  51  76
        44  19  30  60  82  83  63  35   9  52
        20  29  59  81  95  96  84  64  36  10
        """, Pattern.DIAGONAL, 10,
    )

    // ---------- 2x2 ----------

    @Test
    fun linear2x2() = assertGrid("1 3\n2 4", Pattern.LINEAR, 2)

    @Test
    fun reverseLinear2x2() = assertGrid("1 4\n2 3", Pattern.REVERSE_LINEAR, 2)

    @Test
    fun helix2x2() = assertGrid("1 4\n2 3", Pattern.HELIX, 2)

    @Test
    fun diagonal2x2() = assertGrid("1 3\n4 2", Pattern.DIAGONAL, 2)

    // ---------- Genel özellikler ----------

    @Test
    fun everyLevelAndPatternIsPermutationOfOneToNSquared() {
        for (level in Level.entries) for (pattern in Pattern.entries) {
            val grid = generateGrid(pattern, level)
            val n = level.gridSize
            assertEquals("$pattern $level satır sayısı", n, grid.size)
            grid.forEach { assertEquals("$pattern $level sütun sayısı", n, it.size) }
            assertEquals(
                "$pattern $level 1..N² permütasyonu değil",
                (1..level.cellCount).toList(),
                grid.flatMap { it.toList() }.sorted(),
            )
        }
    }

    @Test
    fun linearFormulaHoldsForAllLevels() {
        for (level in Level.entries) {
            val n = level.gridSize
            val grid = generateGrid(Pattern.LINEAR, n)
            for (i in 0 until n) for (j in 0 until n) assertEquals(j * n + i + 1, grid[i][j])
        }
    }

    @Test
    fun diagonalStartsWithBothMainDiagonalsForAllLevels() {
        for (level in Level.entries) {
            val n = level.gridSize
            val grid = generateGrid(Pattern.DIAGONAL, n)
            for (i in 0 until n) {
                assertEquals("ana köşegen", i + 1, grid[i][i])
                assertEquals("karşı köşegen", n + i + 1, grid[i][n - 1 - i])
            }
        }
    }

    @Test
    fun oddOrTooSmallSizeIsRejected() {
        for (n in listOf(-2, 0, 1, 3, 5)) {
            assertThrows(IllegalArgumentException::class.java) { generateGrid(Pattern.LINEAR, n) }
        }
    }
}
