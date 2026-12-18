package com.sstwstudio.cat2048.data

import android.content.Context
import com.sstwstudio.cat2048.domain.GameState
import com.sstwstudio.cat2048.domain.Snapshot
import com.sstwstudio.cat2048.domain.Tile
import com.sstwstudio.cat2048.domain.isBoardGameOver

data class SavedGame(
    val state: GameState?,
    val bestScore: Int,
    val muted: Boolean,
    val unlocked: Set<Int>,
    val moveCount: Int,
)

class GameRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): SavedGame {
        val best = prefs.getInt(KEY_BEST, 0)
        val muted = prefs.getBoolean(KEY_MUTED, false)
        val unlocked = decodeUnlocked(prefs.getString(KEY_UNLOCKED, null))
        val moveCount = prefs.getInt(KEY_MOVES, 0)
        val state = if (prefs.getBoolean(KEY_HAS_BOARD, false)) decodeState(best) else null
        return SavedGame(
            state = state,
            bestScore = best,
            muted = muted,
            unlocked = unlocked,
            moveCount = if (state == null) 0 else moveCount,
        )
    }

    fun save(state: GameState, muted: Boolean, unlocked: Set<Int>, moveCount: Int) {
        val editor = prefs.edit()
            .putBoolean(KEY_HAS_BOARD, true)
            .putString(KEY_TILES, encodeTiles(state.tiles))
            .putInt(KEY_SCORE, state.score)
            .putInt(KEY_BEST, state.bestScore)
            .putBoolean(KEY_WON, state.hasWon)
            .putBoolean(KEY_WIN_PENDING, state.winCelebrationPending)
            .putLong(KEY_NEXT_ID, state.nextId)
            .putBoolean(KEY_MUTED, muted)
            .putString(KEY_UNLOCKED, unlocked.sorted().joinToString(","))
            .putInt(KEY_MOVES, moveCount)
        val undo = state.undo
        if (undo == null) {
            editor.putBoolean(KEY_HAS_UNDO, false).remove(KEY_UNDO_TILES)
        } else {
            editor.putBoolean(KEY_HAS_UNDO, true)
                .putString(KEY_UNDO_TILES, encodeTiles(undo.tiles))
                .putInt(KEY_UNDO_SCORE, undo.score)
                .putBoolean(KEY_UNDO_WON, undo.hasWon)
                .putBoolean(KEY_UNDO_PENDING, undo.winCelebrationPending)
                .putLong(KEY_UNDO_NEXT, undo.nextId)
        }
        editor.apply()
    }

    private fun decodeState(bestScore: Int): GameState? {
        val tiles = decodeTiles(prefs.getString(KEY_TILES, null)) ?: return null
        if (tiles.isEmpty() || !validBoard(tiles)) return null
        val undo = decodeUndo()
        val nextId = maxOf(
            prefs.getLong(KEY_NEXT_ID, 1L),
            (tiles.maxOfOrNull { it.id } ?: 0L) + 1L,
            (undo?.tiles?.maxOfOrNull { it.id } ?: 0L) + 1L,
        )
        val has2048 = tiles.any { it.value >= 2048 }
        val hasWon = prefs.getBoolean(KEY_WON, false) || has2048
        val pending = prefs.getBoolean(KEY_WIN_PENDING, false) && hasWon
        return GameState(
            tiles = tiles,
            score = prefs.getInt(KEY_SCORE, 0).coerceAtLeast(0),
            bestScore = maxOf(bestScore, prefs.getInt(KEY_SCORE, 0).coerceAtLeast(0)),
            hasWon = hasWon,
            winCelebrationPending = pending,
            isGameOver = isBoardGameOver(tiles),
            undo = undo,
            nextId = nextId,
        )
    }

    private fun decodeUndo(): Snapshot? {
        if (!prefs.getBoolean(KEY_HAS_UNDO, false)) return null
        val tiles = decodeTiles(prefs.getString(KEY_UNDO_TILES, null)) ?: return null
        if (!validBoard(tiles)) return null
        return Snapshot(
            tiles = tiles,
            score = prefs.getInt(KEY_UNDO_SCORE, 0).coerceAtLeast(0),
            hasWon = prefs.getBoolean(KEY_UNDO_WON, false),
            winCelebrationPending = prefs.getBoolean(KEY_UNDO_PENDING, false),
            nextId = prefs.getLong(KEY_UNDO_NEXT, 1L),
        )
    }

    private fun validBoard(tiles: List<Tile>): Boolean {
        if (tiles.any { it.row !in 0..3 || it.col !in 0..3 || it.value <= 0 }) return false
        return tiles.map { it.row to it.col }.distinct().size == tiles.size &&
            tiles.map { it.id }.distinct().size == tiles.size
    }

    private fun encodeTiles(tiles: List<Tile>): String =
        tiles.joinToString(";") { "${it.id},${it.value},${it.row},${it.col}" }

    private fun decodeTiles(raw: String?): List<Tile>? {
        if (raw.isNullOrBlank()) return emptyList()
        val tiles = mutableListOf<Tile>()
        for (part in raw.split(";")) {
            val bits = part.split(",")
            if (bits.size != 4) return null
            val id = bits[0].toLongOrNull() ?: return null
            val value = bits[1].toIntOrNull() ?: return null
            val row = bits[2].toIntOrNull() ?: return null
            val col = bits[3].toIntOrNull() ?: return null
            tiles += Tile(id, value, row, col)
        }
        return tiles
    }

    private fun decodeUnlocked(raw: String?): Set<Int> {
        val parsed = raw?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            ?.filter { it in KNOWN_TIERS }
            ?.toSet()
            .orEmpty()
        return if (parsed.isEmpty()) setOf(2, 4) else parsed
    }

    private companion object {
        const val PREFS = "cat2048"
        const val KEY_HAS_BOARD = "has_board"
        const val KEY_TILES = "tiles"
        const val KEY_SCORE = "score"
        const val KEY_BEST = "best"
        const val KEY_WON = "won"
        const val KEY_WIN_PENDING = "win_pending"
        const val KEY_NEXT_ID = "next_id"
        const val KEY_HAS_UNDO = "has_undo"
        const val KEY_UNDO_TILES = "undo_tiles"
        const val KEY_UNDO_SCORE = "undo_score"
        const val KEY_UNDO_WON = "undo_won"
        const val KEY_UNDO_PENDING = "undo_pending"
        const val KEY_UNDO_NEXT = "undo_next"
        const val KEY_MUTED = "muted"
        const val KEY_UNLOCKED = "unlocked"
        const val KEY_MOVES = "moves"

        val KNOWN_TIERS = setOf(2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048)
    }
}
