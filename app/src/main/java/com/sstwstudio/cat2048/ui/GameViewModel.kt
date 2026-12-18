package com.sstwstudio.cat2048.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sstwstudio.cat2048.data.GameRepository
import com.sstwstudio.cat2048.domain.Direction
import com.sstwstudio.cat2048.domain.GameEngine
import com.sstwstudio.cat2048.domain.GameState
import com.sstwstudio.cat2048.domain.KotlinRandomSource
import com.sstwstudio.cat2048.domain.MoveResult
import com.sstwstudio.cat2048.domain.Tile
import com.sstwstudio.cat2048.domain.TileMotion
import com.sstwstudio.cat2048.sound.SoundBoard
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RenderTile(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val spawned: Boolean,
    val merged: Boolean,
    val consumed: Boolean,
    val pulse: Int,
)

data class UiState(
    val state: GameState,
    val muted: Boolean,
    val unlocked: Set<Int>,
    val moveCount: Int,
    val showEncyclopedia: Boolean = false,
    val showRestartConfirm: Boolean = false,
    val spawnIds: Set<Long> = emptySet(),
    val mergedIds: Set<Long> = emptySet(),
    val ghosts: List<TileMotion> = emptyList(),
    val pulse: Int = 0,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = GameEngine(KotlinRandomSource())
    private val repository = GameRepository(application)
    private val sound = SoundBoard(application)
    private var ghostJob: Job? = null

    var ui by mutableStateOf(initialUi())
        private set

    fun renderTiles(): List<RenderTile> {
        val current = ui
        val live = current.state.tiles.map { tile ->
            RenderTile(
                id = tile.id,
                value = tile.value,
                row = tile.row,
                col = tile.col,
                spawned = tile.id in current.spawnIds,
                merged = tile.id in current.mergedIds,
                consumed = false,
                pulse = current.pulse,
            )
        }
        val ghosts = current.ghosts.map { motion ->
            RenderTile(
                id = motion.id,
                value = motion.fromValue,
                row = motion.toRow,
                col = motion.toCol,
                spawned = false,
                merged = false,
                consumed = true,
                pulse = current.pulse,
            )
        }
        return live + ghosts
    }

    fun onSwipe(direction: Direction) {
        val current = ui
        if (current.showEncyclopedia || current.showRestartConfirm) return
        if (current.state.winCelebrationPending || current.state.isGameOver) return
        val result = engine.move(current.state, direction)
        if (!result.changed) return
        val unlocked = unlockAll(current.unlocked, result.state.tiles)
        val fresh = unlocked - current.unlocked
        val next = current.copy(
            state = result.state,
            unlocked = unlocked,
            moveCount = current.moveCount + 1,
            showRestartConfirm = false,
            spawnIds = setOfNotNull(result.spawned?.id),
            mergedIds = result.mergedIds,
            ghosts = result.motions.filter { it.consumed },
            pulse = current.pulse + 1,
        )
        ui = next
        persist(next)
        scheduleGhostClear(next.pulse)
        playMoveSound(current, result, fresh)
    }

    fun onUndo() {
        val current = ui
        if (!current.state.canUndo || current.state.winCelebrationPending || current.state.isGameOver) return
        val restored = engine.undo(current.state)
        val next = current.copy(
            state = restored,
            moveCount = (current.moveCount - 1).coerceAtLeast(0),
            spawnIds = emptySet(),
            mergedIds = emptySet(),
            ghosts = emptyList(),
            pulse = current.pulse + 1,
        )
        ui = next
        persist(next)
    }

    fun onRestartClicked() {
        val current = ui
        if (current.moveCount > 0 && !current.state.isGameOver) {
            ui = current.copy(showRestartConfirm = true)
        } else {
            startNewGame()
        }
    }

    fun dismissRestart() {
        ui = ui.copy(showRestartConfirm = false)
    }

    fun startNewGame() {
        val current = ui
        val state = engine.newGame(current.state.bestScore)
        val next = current.copy(
            state = state,
            moveCount = 0,
            showRestartConfirm = false,
            showEncyclopedia = false,
            spawnIds = state.tiles.map { it.id }.toSet(),
            mergedIds = emptySet(),
            ghosts = emptyList(),
            pulse = current.pulse + 1,
            unlocked = unlockAll(current.unlocked, state.tiles),
        )
        ui = next
        persist(next)
    }

    fun continueAfterWin() {
        val next = ui.copy(state = engine.acknowledgeWin(ui.state))
        ui = next
        persist(next)
    }

    fun toggleMute() {
        val next = ui.copy(muted = !ui.muted)
        ui = next
        persist(next)
    }

    fun openEncyclopedia() {
        ui = ui.copy(showEncyclopedia = true)
    }

    fun closeEncyclopedia() {
        ui = ui.copy(showEncyclopedia = false)
    }

    override fun onCleared() {
        ghostJob?.cancel()
        sound.release()
    }

    private fun initialUi(): UiState {
        val saved = repository.load()
        val restored = saved.state
        if (restored != null) {
            return UiState(
                state = restored,
                muted = saved.muted,
                unlocked = unlockAll(saved.unlocked, restored.tiles),
                moveCount = saved.moveCount,
            )
        }
        val state = engine.newGame(saved.bestScore)
        return UiState(
            state = state,
            muted = saved.muted,
            unlocked = unlockAll(saved.unlocked, state.tiles),
            moveCount = 0,
            spawnIds = state.tiles.map { it.id }.toSet(),
            pulse = 1,
        ).also(::persist)
    }

    private fun playMoveSound(previous: UiState, result: MoveResult, fresh: Set<Int>) {
        if (previous.muted) return
        val justWon = result.state.winCelebrationPending && !previous.state.winCelebrationPending
        when {
            justWon -> sound.playWin()
            fresh.isNotEmpty() -> sound.playUnlock()
            result.scoreGained > 0 -> {
                val value = result.motions
                    .filter { !it.consumed && it.toValue > it.fromValue }
                    .maxOfOrNull { it.toValue }
                    ?: 4
                sound.playMerge(value)
            }
            else -> sound.playSlide()
        }
    }

    private fun scheduleGhostClear(pulse: Int) {
        ghostJob?.cancel()
        ghostJob = viewModelScope.launch {
            delay(190)
            if (ui.pulse == pulse) {
                ui = ui.copy(ghosts = emptyList())
            }
        }
    }

    private fun persist(snapshot: UiState) {
        repository.save(
            state = snapshot.state,
            muted = snapshot.muted,
            unlocked = snapshot.unlocked,
            moveCount = snapshot.moveCount,
        )
    }

    private fun unlockAll(existing: Set<Int>, tiles: List<Tile>): Set<Int> {
        val found = tiles.asSequence().map { it.value }.filter { it in CatTiers.values }.toSet()
        return existing + found
    }
}
