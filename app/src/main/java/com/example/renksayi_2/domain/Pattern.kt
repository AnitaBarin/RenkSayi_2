package com.example.renksayi_2.domain

/**
 * 1..N² sayılarının grid hücrelerine yerleşme deseni ve desene bağlı puan/süre sabitleri.
 * Yerleşim kuralları [generateGrid] içinde, puan/süre formülleri `Scoring.kt` içindedir.
 *
 * @property baseCoefficient temel katsayı: temel puan = baseCoefficient · d
 * @property timeCoefficientTenths süre katsayısının onda biri cinsinden tam sayı değeri
 *   (1.2 → 12). Ondalık hatasını azaltmak için böyle saklanır; [timeCoefficient] gerçek değeri verir.
 * @property typeTimeMultiplier tip zaman çarpanı: süre puanı = kalan süre · typeTimeMultiplier · d
 */
enum class Pattern(
    val baseCoefficient: Int,
    val timeCoefficientTenths: Int,
    val typeTimeMultiplier: Int,
) {
    /** Sütun sütun, her sütun tepeden aşağı: value(i, j) = j·N + i + 1. */
    LINEAR(baseCoefficient = 10, timeCoefficientTenths = 10, typeTimeMultiplier = 1),

    /** Sütunlarda yılan: çift sütun tepeden aşağı, tek sütun alttan yukarı. */
    REVERSE_LINEAR(baseCoefficient = 15, timeCoefficientTenths = 12, typeTimeMultiplier = 2),

    /** (0,0)'dan başlayıp aşağı → sağa → yukarı → sola yönünde içe doğru spiral. */
    HELIX(baseCoefficient = 20, timeCoefficientTenths = 14, typeTimeMultiplier = 3),

    /** İç içe X: önce iki ana köşegen, sonra X'ten dışa doğru halka halka V kolları. */
    DIAGONAL(baseCoefficient = 25, timeCoefficientTenths = 16, typeTimeMultiplier = 4);

    /** Süre katsayısı (LINEAR 1.0, REVERSE_LINEAR 1.2, HELIX 1.4, DIAGONAL 1.6). */
    val timeCoefficient: Double get() = timeCoefficientTenths / 10.0
}
