package com.example.renksayi_2.domain

import kotlin.math.max

/*
 * Puan ve süre hesapları. Hepsi saf ve yan etkisizdir.
 * d: zorluk seviyesi (1..6), N = 2·d, hücre sayısı = N². Süreler saniye cinsindendir.
 * Desen sabitleri [Pattern] içinde tek yerde tutulur.
 */

/** Bitmesi gereken süre = N² · süreKatsayı. */
fun bitmesiGerekenSure(pattern: Pattern, d: Int): Double {
    val cells = Level.fromNumber(d).cellCount
    // N² · (onda bir katsayı) tam sayı çarpımı, sonra tek bir bölme: 1.2 gibi değerlerdeki ondalık hatası birikmez.
    return cells * pattern.timeCoefficientTenths / 10.0
}

/** Kalan süre = bitmesi gereken − oyuncu süresi. Süre aşılırsa 0'a sabitlenir. */
fun kalanSure(pattern: Pattern, d: Int, oyuncuSuresi: Double): Double {
    require(oyuncuSuresi >= 0.0) { "Oyuncu süresi negatif ya da NaN olamaz: $oyuncuSuresi" }
    return max(0.0, bitmesiGerekenSure(pattern, d) - oyuncuSuresi)
}

/** Temel puan = temelKatsayı · d. */
fun temelPuan(pattern: Pattern, d: Int): Int = pattern.baseCoefficient * Level.fromNumber(d).number

/** Süre puanı = kalan süre · tipZamanÇarpanı · d (ondalık kısım atılır). */
fun surePuani(pattern: Pattern, d: Int, oyuncuSuresi: Double): Int =
    (kalanSure(pattern, d, oyuncuSuresi) * pattern.typeTimeMultiplier * d).toInt()

/** Toplam puan = temel puan + süre puanı. */
fun toplamPuan(pattern: Pattern, d: Int, oyuncuSuresi: Double): Int =
    temelPuan(pattern, d) + surePuani(pattern, d, oyuncuSuresi)
