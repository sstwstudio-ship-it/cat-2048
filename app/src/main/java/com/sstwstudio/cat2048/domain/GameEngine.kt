package com.sstwstudio.cat2048.domain

enum class Direction {
    LEFT,
    RIGHT,
    UP,
    DOWN,
}

data class Tile(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
)

/**
 * Movement produced by one swipe. A consumed tile slides into the survivor and is removed.
 */
data class TileMotion(
    val id: Long,
    val fromRow: Int,
    val fromCol: Int,
    val toRow: Int,
    val toCol: Int,
    val fromValue: Int,
    val toValue: Int,
    val consumed: Boolean,
)

data class Snapshot(
    val tiles: List<Tile>,
    val score: Int,
    val hasWon: Boolean,
    val winCelebrationPending: Boolean,
    val nextId: Long,
)

data class GameState(
    val tiles: List<Tile>,
    val score: Int,
    val bestScore: Int,
    val hasWon: Boolean,
    val winCelebrationPending: Boolean,
    val isGameOver: Boolean,
    val undo: Snapshot?,
    val nextId: Long,
) {
    val canUndo: Boolean get() = undo != null

    fun grid(size: Int = 4): List<List<Int>> {
        val rows = List(size) { MutableList(size) { 0 } }
        for (tile in tiles) {
            rows[tile.row][tile.col] = tile.value
        }
        return rows.map { it.toList() }
    }
}

data class MoveResult(
    val state: GameState,
    val changed: Boolean,
    val motions: List<TileMotion>,
    val spawned: Tile?,
    val mergedIds: Set<Long>,
    val scoreGained: Int,
)

fun interface RandomSource {
    /** Returns an integer in `[0, bound)`. */
    fun nextInt(bound: Int): Int
}

class KotlinRandomSource(
    private val random: kotlin.random.Random = kotlin.random.Random.Default,
) : RandomSource {
    override fun nextInt(bound: Int): Int = random.nextInt(bound)
}

fun isBoardGameOver(tiles: List<Tile>, size: Int = 4): Boolean {
    if (tiles.size < size * size) return false
    val grid = Array(size) { IntArray(size) }
    for (tile in tiles) {
        if (tile.row !in 0 until size || tile.col !in 0 until size) return false
        if (grid[tile.row][tile.col] != 0) return false
        grid[tile.row][tile.col] = tile.value
    }
    for (row in 0 until size) {
        for (col in 0 until size) {
            val value = grid[row][col]
            if (value == 0) return false
            if (col + 1 < size && grid[row][col + 1] == value) return false
            if (row + 1 < size && grid[row + 1][col] == value) return false
        }
    }
    return true
}

/**
 * Pure 2048 rules. Every method returns a new state and does not keep hidden mutable game data.
 * A new tile is 2 (90%) or 4 (10%), chosen by `random.nextInt(10) == 0`.
 */
class GameEngine(
    private val random: RandomSource,
    private val size: Int = 4,
) {
    fun newGame(bestScore: Int = 0): GameState {
        val first = spawn(emptyList(), nextId = 1L)
        val second = spawn(listOf(first.first), first.second)
        return GameState(
            tiles = listOf(first.first, second.first),
            score = 0,
            bestScore = bestScore,
            hasWon = false,
            winCelebrationPending = false,
            isGameOver = false,
            undo = null,
            nextId = second.second,
        )
    }

    fun fromGrid(
        rows: List<List<Int>>,
        score: Int = 0,
        bestScore: Int = score,
        hasWon: Boolean = false,
        winCelebrationPending: Boolean = false,
        undo: Snapshot? = null,
    ): GameState {
        require(rows.size == size) { "expected $size rows" }
        val tiles = mutableListOf<Tile>()
        var nextId = 1L
        for (row in 0 until size) {
            require(rows[row].size == size) { "expected $size columns" }
            for (col in 0 until size) {
                val value = rows[row][col]
                if (value != 0) {
                    tiles += Tile(nextId, value, row, col)
                    nextId += 1
                }
            }
        }
        return GameState(
            tiles = tiles,
            score = score,
            bestScore = maxOf(bestScore, score),
            hasWon = hasWon,
            winCelebrationPending = winCelebrationPending,
            isGameOver = isBoardGameOver(tiles, size),
            undo = undo,
            nextId = nextId,
        )
    }

    fun move(state: GameState, direction: Direction): MoveResult {
        if (state.isGameOver) {
            return unchanged(state)
        }
        val slid = slide(state.tiles, direction)
        if (!slid.changed) {
            return unchanged(state)
        }
        val (spawned, nextId) = spawn(slid.tiles, state.nextId)
        val tiles = slid.tiles + spawned
        val score = state.score + slid.scoreGained
        val justWon = !state.hasWon && slid.motions.any { motion ->
            !motion.consumed && motion.toValue >= WIN_VALUE && motion.fromValue < WIN_VALUE
        }
        return MoveResult(
            state = GameState(
                tiles = tiles,
                score = score,
                bestScore = maxOf(state.bestScore, score),
                hasWon = state.hasWon || justWon,
                winCelebrationPending = state.winCelebrationPending || justWon,
                isGameOver = isBoardGameOver(tiles, size),
                undo = Snapshot(
                    tiles = state.tiles,
                    score = state.score,
                    hasWon = state.hasWon,
                    winCelebrationPending = state.winCelebrationPending,
                    nextId = state.nextId,
                ),
                nextId = nextId,
            ),
            changed = true,
            motions = slid.motions,
            spawned = spawned,
            mergedIds = slid.mergedIds,
            scoreGained = slid.scoreGained,
        )
    }

    fun acknowledgeWin(state: GameState): GameState = state.copy(winCelebrationPending = false)

    fun undo(state: GameState): GameState {
        val snapshot = state.undo ?: return state
        return state.copy(
            tiles = snapshot.tiles,
            score = snapshot.score,
            hasWon = snapshot.hasWon,
            winCelebrationPending = snapshot.winCelebrationPending,
            isGameOver = isBoardGameOver(snapshot.tiles, size),
            undo = null,
            nextId = snapshot.nextId,
        )
    }

    private fun unchanged(state: GameState) = MoveResult(
        state = state,
        changed = false,
        motions = emptyList(),
        spawned = null,
        mergedIds = emptySet(),
        scoreGained = 0,
    )

    private data class SlideOut(
        val tiles: List<Tile>,
        val motions: List<TileMotion>,
        val scoreGained: Int,
        val changed: Boolean,
        val mergedIds: Set<Long>,
    )

    private fun slide(tiles: List<Tile>, direction: Direction): SlideOut {
        val grid = Array(size) { arrayOfNulls<Tile>(size) }
        for (tile in tiles) {
            grid[tile.row][tile.col] = tile
        }
        val motions = mutableListOf<TileMotion>()
        val result = mutableListOf<Tile>()
        val mergedIds = mutableSetOf<Long>()
        var score = 0

        val lines = when (direction) {
            Direction.LEFT -> (0 until size).map { row -> (0 until size).map { col -> row to col } }
            Direction.RIGHT -> (0 until size).map { row -> (size - 1 downTo 0).map { col -> row to col } }
            Direction.UP -> (0 until size).map { col -> (0 until size).map { row -> row to col } }
            Direction.DOWN -> (0 until size).map { col -> (size - 1 downTo 0).map { row -> row to col } }
        }

        for (line in lines) {
            val compact = line.mapNotNull { (row, col) ->
                grid[row][col]?.let { tile -> tile to (row to col) }
            }
            var read = 0
            var write = 0
            while (read < compact.size) {
                val (tile, from) = compact[read]
                val dest = line[write]
                if (read + 1 < compact.size && compact[read + 1].first.value == tile.value) {
                    val (other, otherFrom) = compact[read + 1]
                    val merged = tile.value * 2
                    result += Tile(tile.id, merged, dest.first, dest.second)
                    mergedIds += tile.id
                    score += merged
                    motions += TileMotion(
                        id = tile.id,
                        fromRow = from.first,
                        fromCol = from.second,
                        toRow = dest.first,
                        toCol = dest.second,
                        fromValue = tile.value,
                        toValue = merged,
                        consumed = false,
                    )
                    motions += TileMotion(
                        id = other.id,
                        fromRow = otherFrom.first,
                        fromCol = otherFrom.second,
                        toRow = dest.first,
                        toCol = dest.second,
                        fromValue = other.value,
                        toValue = merged,
                        consumed = true,
                    )
                    read += 2
                } else {
                    result += Tile(tile.id, tile.value, dest.first, dest.second)
                    if (from.first != dest.first || from.second != dest.second) {
                        motions += TileMotion(
                            id = tile.id,
                            fromRow = from.first,
                            fromCol = from.second,
                            toRow = dest.first,
                            toCol = dest.second,
                            fromValue = tile.value,
                            toValue = tile.value,
                            consumed = false,
                        )
                    }
                    read += 1
                }
                write += 1
            }
        }

        val before = tiles.map { Triple(it.value, it.row, it.col) }.toSet()
        val after = result.map { Triple(it.value, it.row, it.col) }.toSet()
        return SlideOut(
            tiles = result,
            motions = motions,
            scoreGained = score,
            changed = before != after,
            mergedIds = mergedIds,
        )
    }

    private fun spawn(tiles: List<Tile>, nextId: Long): Pair<Tile, Long> {
        val occupied = tiles.map { it.row to it.col }.toSet()
        val boardSize = size
        val empty = buildList {
            for (row in 0 until boardSize) {
                for (col in 0 until boardSize) {
                    if ((row to col) !in occupied) add(row to col)
                }
            }
        }
        require(empty.isNotEmpty()) { "no empty cell to spawn into" }
        val cell = empty[random.nextInt(empty.size)]
        val value = if (random.nextInt(10) == 0) 4 else 2
        return Tile(nextId, value, cell.first, cell.second) to (nextId + 1)
    }

    private companion object {
        const val WIN_VALUE = 2048
    }
}
