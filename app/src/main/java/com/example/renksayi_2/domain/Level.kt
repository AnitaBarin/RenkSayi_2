package com.example.renksayi_2.domain

/**
 * Zorluk seviyesi. Seviye s için grid boyutu N = 2·s ve hücreler 1..N² ile dolar.
 */
enum class Level(val number: Int) {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(4),
    LEVEL_5(5),
    LEVEL_6(6);

    /** Grid kenar uzunluğu (N). */
    val gridSize: Int get() = 2 * number

    /** Hücre sayısı ve aynı zamanda griddeki en büyük sayı (N²). */
    val cellCount: Int get() = gridSize * gridSize

    companion object {
        fun fromNumber(number: Int): Level =
            entries.firstOrNull { it.number == number }
                ?: throw IllegalArgumentException("Geçersiz seviye: $number (1..${entries.size} olmalı)")
    }
}
