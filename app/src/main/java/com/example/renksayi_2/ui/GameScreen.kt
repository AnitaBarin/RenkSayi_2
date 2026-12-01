package com.example.renksayi_2.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.renksayi_2.R
import com.example.renksayi_2.domain.GameStatus
import com.example.renksayi_2.domain.Level
import com.example.renksayi_2.domain.Pattern
import com.example.renksayi_2.viewmodel.GameUiState
import com.example.renksayi_2.viewmodel.GameViewModel

private val CorrectColor = Color(0xFF43A047)
private val WrongColor = Color(0xFFE53935)

@StringRes
private fun Pattern.labelRes(): Int = when (this) {
    Pattern.LINEAR -> R.string.game_pattern_linear
    Pattern.REVERSE_LINEAR -> R.string.game_pattern_reverse_linear
    Pattern.HELIX -> R.string.game_pattern_helix
    Pattern.DIAGONAL -> R.string.game_pattern_diagonal
}

@StringRes
private fun GameStatus.messageRes(): Int = when (this) {
    GameStatus.WON -> R.string.game_status_won
    GameStatus.LOST_WRONG -> R.string.game_status_lost_wrong
    GameStatus.LOST_TIME -> R.string.game_status_lost_time
    GameStatus.IN_PROGRESS -> R.string.game_status_won // gösterilmez
}

@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var level by rememberSaveable { mutableIntStateOf(state.level) }
    var pattern by rememberSaveable { mutableStateOf(state.pattern) }

    BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp)) {
        val controls = @Composable { modifier: Modifier ->
            Controls(
                level = level,
                pattern = pattern,
                onLevel = { level = it },
                onPattern = { pattern = it },
                onStart = { viewModel.startGame(level, pattern) },
                modifier = modifier,
            )
        }
        val onCellTap = remember(viewModel) { { row: Int, col: Int -> viewModel.onCellTap(row, col) } }
        val board = @Composable { modifier: Modifier ->
            // Süre alanları bilerek verilmez: aksi halde her tikte tüm grid yeniden işlenir.
            Board(
                grid = state.grid,
                markedCorrect = state.markedCorrect,
                markedWrong = state.markedWrong,
                enabled = state.isPlaying,
                onCellTap = onCellTap,
                modifier = modifier,
            )
        }
        val controlsWidth = maxWidth * 0.38f
        val statsWidth = maxWidth * 0.18f
        if (maxWidth > maxHeight) {
            // Uygulama yataya sabit: kontroller solda, grid ortada, oyun bilgileri sağda (kaydırmadan görünür).
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                controls(Modifier.width(controlsWidth).fillMaxHeight())
                board(Modifier.weight(1f).fillMaxHeight())
                Stats(state, Modifier.width(statsWidth).verticalScroll(rememberScrollState()))
            }
        } else {
            // Bölünmüş ekran gibi dar pencereler için yedek düzen.
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                controls(Modifier.fillMaxWidth())
                Stats(state, Modifier.fillMaxWidth())
                board(Modifier.weight(1f).fillMaxWidth())
            }
        }
    }

    if (state.showResult) {
        ResultDialog(
            state = state,
            onPlayAgain = { viewModel.startGame(state.level, state.pattern) },
            onDismiss = viewModel::dismissResult,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Controls(
    level: Int,
    pattern: Pattern,
    onLevel: (Int) -> Unit,
    onPattern: (Pattern) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Kısa ekranda yalnızca seçiciler kayar; "Başla" her zaman görünür kalır.
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringResource(R.string.game_level_label), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Level.entries.forEach { l ->
                    FilterChip(
                        selected = l.number == level,
                        onClick = { onLevel(l.number) },
                        label = { Text(l.number.toString()) },
                    )
                }
            }
            Text(stringResource(R.string.game_pattern_label), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pattern.entries.forEach { p ->
                    FilterChip(
                        selected = p == pattern,
                        onClick = { onPattern(p) },
                        label = { Text(stringResource(p.labelRes())) },
                    )
                }
            }
        }
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.game_start))
        }
    }
}

/** Hedef, kalan süre ve hata sayacı; oyun başlamadıysa yönlendirme metni. */
@Composable
private fun Stats(state: GameUiState, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (state.started) {
            Text(
                text = stringResource(R.string.game_target, state.target),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Text(stringResource(R.string.game_time, state.remainingSeconds))
            LinearProgressIndicator(
                progress = {
                    if (state.totalSeconds > 0) (state.remainingSeconds / state.totalSeconds).toFloat() else 0f
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(stringResource(R.string.game_wrong, state.wrongCount, state.maxWrong))
        } else {
            Text(stringResource(R.string.game_hint), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Board(
    grid: List<List<Int>>,
    markedCorrect: Set<Pair<Int, Int>>,
    markedWrong: Set<Pair<Int, Int>>,
    enabled: Boolean,
    onCellTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val n = grid.size
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        if (n == 0) return@BoxWithConstraints
        // Kare oranlı grid: kenar, kullanılabilir alanın kısa kenarına sığar (12×12 dahil).
        // Tam piksele aşağı yuvarlanır; aksi halde yuvarlama son sütunu/satırı daraltır.
        val cellPx = minOf(constraints.maxWidth, constraints.maxHeight) / n
        val cellSize: Dp = with(LocalDensity.current) { cellPx.toDp() }
        val fontSize = with(LocalDensity.current) { (cellSize * 0.4f).toSp() }
        // Ayrı çizim katmanı: süre değişince grid'in çizimi tekrarlanmaz.
        Column(Modifier.graphicsLayer()) {
            for (row in 0 until n) {
                Row {
                    for (col in 0 until n) {
                        val cell = row to col
                        Cell(
                            value = grid[row][col],
                            markColor = when (cell) {
                                in markedCorrect -> CorrectColor
                                in markedWrong -> WrongColor
                                else -> null
                            },
                            size = cellSize,
                            fontSize = fontSize,
                            enabled = enabled,
                            onClick = { onCellTap(row, col) },
                        )
                    }
                }
            }
        }
    }
}

/** Tek hücre; ayrı composable olduğu için bir dokunuşta yalnızca değişen hücre yeniden işlenir. */
@Composable
private fun Cell(
    value: Int,
    markColor: Color?,
    size: Dp,
    fontSize: TextUnit,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .border(0.5.dp, MaterialTheme.colorScheme.outline)
            .background(markColor ?: MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = value.toString(),
            fontSize = fontSize,
            lineHeight = fontSize,
            maxLines = 1,
            color = if (markColor == null) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
        )
    }
}

@Composable
private fun ResultDialog(state: GameUiState, onPlayAgain: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        // Oyun biterken hücreye yapılan fazladan dokunuş sonucu kapatmasın.
        properties = DialogProperties(dismissOnClickOutside = false),
        title = { Text(stringResource(state.status.messageRes())) },
        text = { Text(stringResource(R.string.game_score, state.score), fontSize = 20.sp) },
        confirmButton = { Button(onClick = onPlayAgain) { Text(stringResource(R.string.game_play_again)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.game_close)) } },
    )
}
