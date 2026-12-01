package com.example.renksayi_2.domain

/**
 * [pattern] desenine göre N×N grid üretir; hücreler 1..N² sayılarıyla, her biri tam bir kez dolar.
 *
 * Dönen dizi `grid[i][j]` biçimindedir: `i` satır, `j` sütun, ikisi de 0-indeksli.
 *
 * @param n 2 veya daha büyük çift sayı olmalı (seviye s için n = 2·s).
 */
fun generateGrid(pattern: Pattern, n: Int): Array<IntArray> {
    require(n >= 2 && n % 2 == 0) { "Grid boyutu 2 veya daha büyük bir çift sayı olmalı: $n" }
    val grid = Array(n) { IntArray(n) }
    when (pattern) {
        Pattern.LINEAR -> fillLinear(grid, n)
        Pattern.REVERSE_LINEAR -> fillReverseLinear(grid, n)
        Pattern.HELIX -> fillHelix(grid, n)
        Pattern.DIAGONAL -> fillDiagonal(grid, n)
    }
    return grid
}

fun generateGrid(pattern: Pattern, level: Level): Array<IntArray> = generateGrid(pattern, level.gridSize)

private fun fillLinear(grid: Array<IntArray>, n: Int) {
    for (i in 0 until n) for (j in 0 until n) {
        grid[i][j] = j * n + i + 1
    }
}

private fun fillReverseLinear(grid: Array<IntArray>, n: Int) {
    for (i in 0 until n) for (j in 0 until n) {
        grid[i][j] = if (j % 2 == 0) j * n + i + 1 else j * n + (n - 1 - i) + 1
    }
}

private fun fillHelix(grid: Array<IntArray>, n: Int) {
    // Yön sırası: aşağı, sağa, yukarı, sola.
    val di = intArrayOf(1, 0, -1, 0)
    val dj = intArrayOf(0, 1, 0, -1)
    var i = 0
    var j = 0
    var dir = 0
    val last = n * n
    for (value in 1..last) {
        grid[i][j] = value
        if (value == last) break
        var ni = i + di[dir]
        var nj = j + dj[dir]
        if (ni !in 0 until n || nj !in 0 until n || grid[ni][nj] != 0) {
            dir = (dir + 1) % 4
            ni = i + di[dir]
            nj = j + dj[dir]
        }
        i = ni
        j = nj
    }
}

/**
 * Köşegenler: d1 = i − j (↘ yönü), d2 = i + j (↙ yönü).
 *
 * - Halka 0: ana köşegen (d1 = 0) i = 0→N−1, sonra karşı köşegen (d2 = N−1) i = 0→N−1.
 * - Halka k = 1..N/2−1, kol uzunluğu L = N/2 − k, çeyrek sırası ÜST → ALT → SOL → SAĞ;
 *   her çeyrek iki koldan oluşur (aşağıdaki döngüler). Son halka kenar ortalarını doldurur.
 */
private fun fillDiagonal(grid: Array<IntArray>, n: Int) {
    var next = 1
    fun put(i: Int, j: Int) {
        check(grid[i][j] == 0) { "DIAGONAL: ($i,$j) hücresi iki kez dolduruldu" }
        grid[i][j] = next++
    }

    for (i in 0 until n) put(i, i)          // d1 = 0
    for (i in 0 until n) put(i, n - 1 - i)  // d2 = N−1

    val half = n / 2
    for (k in 1 until half) {
        val len = half - k
        // ÜST
        for (i in 0 until len) put(i, i + k)                    // d1 = −k
        for (i in len - 1 downTo 0) put(i, n - 1 - k - i)       // d2 = N−1−k
        // ALT
        for (i in n - 1 downTo n - len) put(i, n - 1 + k - i)   // d2 = N−1+k
        for (i in n - len until n) put(i, i - k)                // d1 = +k
        // SOL
        for (i in k until k + len) put(i, i - k)                // d1 = +k
        for (i in half until half + len) put(i, n - 1 - k - i)  // d2 = N−1−k
        // SAĞ
        for (i in k until k + len) put(i, n - 1 + k - i)        // d2 = N−1+k
        for (i in half until half + len) put(i, i + k)          // d1 = −k
    }
    check(next == n * n + 1) { "DIAGONAL: ${next - 1} hücre doldu, ${n * n} bekleniyordu" }
}
