package com.example.renksayi_2.domain

/** Oyun durumu. Kullanıcıya gösterilecek metinler `res/values/strings.xml` içindeki `game_status_*` kaynaklarıdır. */
enum class GameStatus { IN_PROGRESS, WON, LOST_WRONG, LOST_TIME }

/**
 * d seviyesinde izin verilen yanlış sayısı: 4·d, seviye 1'de ise 2.
 * Bu sayıyı aşan ilk yanlış oyunu kaybettirir.
 *
 * Seviye 1'de (2×2) yalnızca 3 yanlış hücre vardır; 4 hak verilseydi hak hiç bitemezdi.
 */
fun maxWrong(d: Int): Int = when (val level = Level.fromNumber(d)) {
    Level.LEVEL_1 -> 2
    else -> level.number * 4
}

/**
 * Oyun durumunu saf biçimde değerlendirir. Öncelik sırası: hak aşımı → kazanma → süre bitimi.
 *
 * @param totalCorrect griddeki doğru hücre sayısı
 * @param markedCorrect oyuncunun işaretlediği doğru hücre sayısı
 * @param wrongCount oyuncunun yaptığı yanlış işaret sayısı
 * @param maxWrong izin verilen en fazla yanlış sayısı (bkz. [maxWrong])
 * @param timeUp süre doldu mu
 */
fun evaluate(totalCorrect: Int, markedCorrect: Int, wrongCount: Int, maxWrong: Int, timeUp: Boolean): GameStatus {
    require(totalCorrect >= 0 && markedCorrect in 0..totalCorrect) {
        "Geçersiz doğru sayısı: işaretli=$markedCorrect, toplam=$totalCorrect"
    }
    require(wrongCount >= 0 && maxWrong >= 0) { "Geçersiz yanlış sayısı: yanlış=$wrongCount, sınır=$maxWrong" }

    if (wrongCount > maxWrong) return GameStatus.LOST_WRONG // örn. d=5: 21. yanlış kaybettirir
    if (markedCorrect == totalCorrect) return GameStatus.WON
    if (timeUp) return GameStatus.LOST_TIME
    return GameStatus.IN_PROGRESS
}
