package com.example.renksayi_2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.renksayi_2.domain.GameStatus
import com.example.renksayi_2.domain.Level
import com.example.renksayi_2.domain.Pattern
import com.example.renksayi_2.domain.TargetRule
import com.example.renksayi_2.domain.bitmesiGerekenSure
import com.example.renksayi_2.domain.correctCells
import com.example.renksayi_2.domain.evaluate
import com.example.renksayi_2.domain.generateGrid
import com.example.renksayi_2.domain.matchesTarget
import com.example.renksayi_2.domain.maxWrong
import com.example.renksayi_2.domain.toplamPuan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random
import kotlin.time.TimeSource

/**
 * Oyun ekranının tek durum nesnesi.
 *
 * @property grid `grid[satır][sütun]`, domain [generateGrid] çıktısının değişmez kopyası
 * @property markedWrong yanlış dokunulan hücreler (kırmızı gösterim ve tekrar dokunmayı yok saymak için)
 * @property totalSeconds bu oyunun süre sınırı ([bitmesiGerekenSure]); ilerleme çubuğu için
 * @property started en az bir oyun başlatıldı mı (başlamadan önce grid boştur)
 * @property resultDismissed sonuç dialogu kullanıcı tarafından kapatıldı mı
 */
data class GameUiState(
    val level: Int = 1,
    val pattern: Pattern = Pattern.LINEAR,
    val grid: List<List<Int>> = emptyList(),
    val target: Int = TargetRule.TARGETS.first,
    val markedCorrect: Set<Pair<Int, Int>> = emptySet(),
    val markedWrong: Set<Pair<Int, Int>> = emptySet(),
    val wrongCount: Int = 0,
    val maxWrong: Int = maxWrong(1),
    val totalCorrect: Int = 0,
    val totalSeconds: Double = 0.0,
    val remainingSeconds: Double = 0.0,
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val score: Int = 0,
    val started: Boolean = false,
    val resultDismissed: Boolean = false,
) {
    val isPlaying: Boolean get() = started && status == GameStatus.IN_PROGRESS
    val showResult: Boolean get() = started && status != GameStatus.IN_PROGRESS && !resultDismissed
}

class GameViewModel(
    private val random: Random = Random.Default,
    private val tickMillis: Long = 100L,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var startMark: TimeSource.Monotonic.ValueTimeMark? = null

    fun startGame(level: Int, pattern: Pattern) {
        timerJob?.cancel()
        val lvl = Level.fromNumber(level)
        val grid = generateGrid(pattern, lvl)
        val target = TargetRule.TARGETS.random(random)
        val total = bitmesiGerekenSure(pattern, level)
        _uiState.value = GameUiState(
            level = level,
            pattern = pattern,
            grid = grid.map { it.toList() },
            target = target,
            maxWrong = maxWrong(level),
            totalCorrect = correctCells(grid, target).size,
            totalSeconds = total,
            remainingSeconds = total,
            status = GameStatus.IN_PROGRESS,
            started = true,
        )
        startTimer(total)
    }

    fun onCellTap(row: Int, col: Int) {
        val s = _uiState.value
        if (!s.isPlaying) return
        val cell = row to col
        if (cell in s.markedCorrect || cell in s.markedWrong) return

        val correct = matchesTarget(s.grid[row][col], s.target)
        val marked = if (correct) s.markedCorrect + cell else s.markedCorrect
        val wrong = if (correct) s.markedWrong else s.markedWrong + cell
        val wrongCount = if (correct) s.wrongCount else s.wrongCount + 1
        // Kazanma anındaki puan için kalan süreyi son tik yerine dokunuş anında ölç.
        val remaining = remainingNow(s.totalSeconds)
        finishOrContinue(
            s.copy(
                markedCorrect = marked,
                markedWrong = wrong,
                wrongCount = wrongCount,
                remainingSeconds = remaining,
            ),
            timeUp = remaining <= 0.0,
        )
    }

    fun dismissResult() {
        _uiState.update { it.copy(resultDismissed = true) }
    }

    /** Kalan süre gerçek saatten ölçülür; delay kaymaları birikmez. */
    private fun remainingNow(totalSeconds: Double): Double {
        val elapsed = startMark?.elapsedNow()?.inWholeMilliseconds ?: 0L
        return max(0.0, totalSeconds - elapsed / 1000.0)
    }

    private fun startTimer(totalSeconds: Double) {
        startMark = TimeSource.Monotonic.markNow()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(tickMillis)
                val remaining = remainingNow(totalSeconds)
                val s = _uiState.value
                if (s.status != GameStatus.IN_PROGRESS) break
                finishOrContinue(s.copy(remainingSeconds = remaining), timeUp = remaining <= 0.0)
                if (remaining <= 0.0) break
            }
        }
    }

    /** Durumu domain [evaluate] ile günceller; oyun bittiyse sayacı durdurur ve puanı hesaplar. */
    private fun finishOrContinue(next: GameUiState, timeUp: Boolean) {
        val status = evaluate(
            totalCorrect = next.totalCorrect,
            markedCorrect = next.markedCorrect.size,
            wrongCount = next.wrongCount,
            maxWrong = next.maxWrong,
            timeUp = timeUp,
        )
        val score = if (status == GameStatus.WON) {
            toplamPuan(next.pattern, next.level, next.totalSeconds - next.remainingSeconds)
        } else {
            0
        }
        _uiState.value = next.copy(status = status, score = score)
        if (status != GameStatus.IN_PROGRESS) timerJob?.cancel()
    }
}
