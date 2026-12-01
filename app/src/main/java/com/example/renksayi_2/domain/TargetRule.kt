package com.example.renksayi_2.domain

/**
 * Hedef–hücre eşleşme kuralının tek kaynağı.
 *
 * Hedef t ∈ [TARGETS]. Bir hücre doğrudur ⟺ (value mod [MODULUS]) == (t mod [MODULUS]),
 * yani t = 4 kalan 0'a karşılık gelir. Kural değişirse yalnızca burası değişir.
 */
object TargetRule {
    const val MODULUS = 4
    val TARGETS: IntRange = 1..MODULUS

    /** Hedefin karşılık geldiği kalan (0..MODULUS−1). Geçersiz hedefte hata fırlatır. */
    fun remainderFor(target: Int): Int {
        require(target in TARGETS) { "Hedef $TARGETS aralığında olmalı: $target" }
        return target.mod(MODULUS)
    }

    fun matches(value: Int, target: Int): Boolean = value.mod(MODULUS) == remainderFor(target)
}

fun matchesTarget(value: Int, target: Int): Boolean = TargetRule.matches(value, target)

/** d seviyesindeki gridde (1..N², N = 2·d) hedefe uyan değerler, artan sırada. */
fun correctValues(d: Int, target: Int): List<Int> {
    TargetRule.remainderFor(target)
    return (1..Level.fromNumber(d).cellCount).filter { matchesTarget(it, target) }
}

/** Gridde hedefe uyan hücrelerin (satır, sütun) koordinatları. */
fun correctCells(grid: Array<IntArray>, target: Int): Set<Pair<Int, Int>> {
    TargetRule.remainderFor(target) // boş gridde de hedefi doğrula
    val result = LinkedHashSet<Pair<Int, Int>>()
    for (i in grid.indices) {
        for (j in grid[i].indices) {
            if (matchesTarget(grid[i][j], target)) result += i to j
        }
    }
    return result
}
