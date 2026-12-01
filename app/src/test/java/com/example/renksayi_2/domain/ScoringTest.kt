package com.example.renksayi_2.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ScoringTest {

    @Test
    fun patternConstantsTable() {
        assertEquals(listOf(10, 15, 20, 25), Pattern.entries.map { it.baseCoefficient })
        assertEquals(listOf(1.0, 1.2, 1.4, 1.6), Pattern.entries.map { it.timeCoefficient })
        assertEquals(listOf(1, 2, 3, 4), Pattern.entries.map { it.typeTimeMultiplier })
    }

    @Test
    fun helixLevel5Example() {
        val p = Pattern.HELIX
        assertEquals(140.0, bitmesiGerekenSure(p, 5), 0.0)
        assertEquals(20.0, kalanSure(p, 5, 120.0), 0.0)
        assertEquals(100, temelPuan(p, 5))
        assertEquals(300, surePuani(p, 5, 120.0))
        assertEquals(400, toplamPuan(p, 5, 120.0))
    }

    @Test
    fun baseScoreTableForAllPatternsAndLevels() {
        val expected = mapOf(
            Pattern.LINEAR to listOf(10, 20, 30, 40, 50, 60),
            Pattern.REVERSE_LINEAR to listOf(15, 30, 45, 60, 75, 90),
            Pattern.HELIX to listOf(20, 40, 60, 80, 100, 120),
            Pattern.DIAGONAL to listOf(25, 50, 75, 100, 125, 150),
        )
        for ((pattern, scores) in expected) {
            assertEquals("$pattern", scores, (1..6).map { temelPuan(pattern, it) })
        }
    }

    @Test
    fun requiredTimeIsCellCountTimesTimeCoefficient() {
        for (pattern in Pattern.entries) for (level in Level.entries) {
            assertEquals(
                "$pattern $level",
                level.cellCount * pattern.timeCoefficient,
                bitmesiGerekenSure(pattern, level.number),
                1e-9,
            )
        }
        assertEquals(4.8, bitmesiGerekenSure(Pattern.REVERSE_LINEAR, 1), 0.0)   // 4 · 1.2
        assertEquals(230.4, bitmesiGerekenSure(Pattern.DIAGONAL, 6), 0.0)       // 144 · 1.6
    }

    @Test
    fun timeScoreAtZeroElapsedMatchesExactIntegerFormula() {
        // Ondalık hatası olmadan beklenen değer: ⌊N² · (süreKatsayı·10) · tipÇarpan · d / 10⌋
        for (pattern in Pattern.entries) for (level in Level.entries) {
            val d = level.number
            val expected = level.cellCount * pattern.timeCoefficientTenths * pattern.typeTimeMultiplier * d / 10
            assertEquals("$pattern $level", expected, surePuani(pattern, d, 0.0))
        }
    }

    @Test
    fun overtimeClampsRemainingTimeToZero() {
        for (pattern in Pattern.entries) for (level in Level.entries) {
            val d = level.number
            for (elapsed in listOf(bitmesiGerekenSure(pattern, d), bitmesiGerekenSure(pattern, d) + 1.0, 10_000.0)) {
                val label = "$pattern $level süre=$elapsed"
                assertEquals(label, 0.0, kalanSure(pattern, d, elapsed), 0.0)
                assertEquals(label, 0, surePuani(pattern, d, elapsed))
                assertEquals(label, temelPuan(pattern, d), toplamPuan(pattern, d, elapsed))
            }
        }
    }

    @Test
    fun fractionalTimeScoreIsTruncated() {
        // LINEAR d=1: bitmesi gereken 4.0; 1.5 sn → kalan 2.5 → 2.5 · 1 · 1 = 2.5 → 2
        assertEquals(2, surePuani(Pattern.LINEAR, 1, 1.5))
        assertEquals(12, toplamPuan(Pattern.LINEAR, 1, 1.5))
    }

    @Test
    fun invalidInputsAreRejected() {
        for (d in listOf(0, 7, -1)) {
            assertThrows(IllegalArgumentException::class.java) { bitmesiGerekenSure(Pattern.LINEAR, d) }
            assertThrows(IllegalArgumentException::class.java) { temelPuan(Pattern.LINEAR, d) }
        }
        for (elapsed in listOf(-0.1, Double.NaN)) {
            assertThrows(IllegalArgumentException::class.java) { kalanSure(Pattern.LINEAR, 1, elapsed) }
        }
    }
}
