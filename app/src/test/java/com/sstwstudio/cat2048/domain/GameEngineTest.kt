package com.sstwstudio.cat2048.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun slideAndMergeLeft() {
        assertSlide(
            rows = listOf("2 2 2 2", "0 0 0 0", "0 0 0 0", "0 0 0 0"),
            direction = Direction.LEFT,
            expected = listOf("4 4 0 0", "0 0 0 0", "0 0 0 0", "0 0 0 0"),
            scoreGained = 8,
        )
        assertSlide(
            rows = listOf("2 0 0 2", "0 4 0 4", "8 0 8 0", "0 0 0 0"),
            direction = Direction.LEFT,
            expected = listOf("4 0 0 0", "8 0 0 0", "16 0 0 0", "0 0 0 0"),
            scoreGained = 28,
        )
        assertSlide(
            rows = listOf("2 2 4 4", "4 4 4 4", "0 0 2 2", "8 0 0 8"),
            direction = Direction.LEFT,
            expected = listOf("4 8 0 0", "8 8 0 0", "4 0 0 0", "16 0 0 0"),
            scoreGained = 12 + 16 + 4 + 16,
        )
    }

    @Test
    fun slideAndMergeRight() {
        assertSlide(
            rows = listOf("2 2 2 2", "0 0 0 0", "0 0 0 0", "0 0 0 0"),
            direction = Direction.RIGHT,
            expected = listOf("0 0 4 4", "0 0 0 0", "0 0 0 0", "0 0 0 0"),
            scoreGained = 8,
        )
        assertSlide(
            rows = listOf("2 0 0 2", "4 0 4 0", "0 8 0 8", "16 0 0 0"),
            direction = Direction.RIGHT,
            expected = listOf("0 0 0 4", "0 0 0 8", "0 0 0 16", "0 0 0 16"),
            scoreGained = 4 + 8 + 16,
        )
    }

    @Test
    fun slideAndMergeUp() {
        assertSlide(
            rows = listOf(
                "2 0 2 4",
                "2 0 2 2",
                "2 0 4 2",
                "2 0 0 0",
            ),
            direction = Direction.UP,
            expected = listOf(
                "4 0 4 4",
                "4 0 4 4",
                "0 0 0 0",
                "0 0 0 0",
            ),
            scoreGained = 8 + 4 + 4,
        )
        assertSlide(
            rows = listOf(
                "0 2 0 0",
                "0 0 0 0",
                "0 0 0 8",
                "0 2 0 8",
            ),
            direction = Direction.UP,
            expected = listOf(
                "0 4 0 16",
                "0 0 0 0",
                "0 0 0 0",
                "0 0 0 0",
            ),
            scoreGained = 4 + 16,
        )
    }

    @Test
    fun slideAndMergeDown() {
        assertSlide(
            rows = listOf(
                "2 0 2 4",
                "2 0 2 2",
                "2 0 4 2",
                "2 0 0 0",
            ),
            direction = Direction.DOWN,
            expected = listOf(
                "0 0 0 0",
                "0 0 0 0",
                "4 0 4 4",
                "4 0 4 4",
            ),
            scoreGained = 8 + 4 + 4,
        )
        assertSlide(
            rows = listOf(
                "2 4 0 8",
                "2 0 0 0",
                "4 0 0 8",
                "0 4 0 0",
            ),
            direction = Direction.DOWN,
            expected = listOf(
                "0 0 0 0",
                "0 0 0 0",
                "4 0 0 0",
                "4 8 0 16",
            ),
            scoreGained = 4 + 8 + 16,
        )
    }

    @Test
    fun singleMergePerTileEdgeCases() {
        assertSlide(
            rows = row("2 2 2 2"),
            direction = Direction.LEFT,
            expected = row("4 4 0 0"),
            scoreGained = 8,
        )
        assertSlide(
            rows = row("2 2 4 0"),
            direction = Direction.LEFT,
            expected = row("4 4 0 0"),
            scoreGained = 4,
        )
        assertSlide(
            rows = row("4 2 2 0"),
            direction = Direction.LEFT,
            expected = row("4 4 0 0"),
            scoreGained = 4,
        )
        assertSlide(
            rows = row("2 2 2 0"),
            direction = Direction.LEFT,
            expected = row("4 2 0 0"),
            scoreGained = 4,
        )
        assertSlide(
            rows = row("4 4 4 4"),
            direction = Direction.LEFT,
            expected = row("8 8 0 0"),
            scoreGained = 16,
        )
        assertSlide(
            rows = row("2 2 2 2"),
            direction = Direction.RIGHT,
            expected = row("0 0 4 4"),
            scoreGained = 8,
        )
        assertSlide(
            rows = row("4 2 2 0"),
            direction = Direction.RIGHT,
            expected = row("0 0 4 4"),
            scoreGained = 4,
        )
        assertSlide(
            rows = column("2 2 2 2"),
            direction = Direction.UP,
            expected = column("4 4 0 0"),
            scoreGained = 8,
        )
        assertSlide(
            rows = column("4 2 2 0"),
            direction = Direction.UP,
            expected = column("4 4 0 0"),
            scoreGained = 4,
        )
        assertSlide(
            rows = column("2 2 4 0"),
            direction = Direction.DOWN,
            expected = column("0 0 4 4"),
            scoreGained = 4,
        )
    }

    @Test
    fun gapsDoNotBlockMerges() {
        assertSlide(
            rows = row("2 0 0 2"),
            direction = Direction.LEFT,
            expected = row("4 0 0 0"),
            scoreGained = 4,
        )
        assertSlide(
            rows = row("2 0 0 2"),
            direction = Direction.RIGHT,
            expected = row("0 0 0 4"),
            scoreGained = 4,
        )
        assertSlide(
            rows = row("0 2 0 2"),
            direction = Direction.LEFT,
            expected = row("4 0 0 0"),
            scoreGained = 4,
        )
    }

    @Test
    fun mergeMotionsMarkTheConsumedTileOnce() {
        val result = move(
            rows = row("2 2 0 0"),
            direction = Direction.LEFT,
            spawnIndex = 10,
            spawnRoll = 1,
        )
        val consumed = result.motions.filter { it.consumed }
        val survivors = result.motions.filter { !it.consumed && it.toValue != it.fromValue }
        assertEquals(1, consumed.size)
        assertEquals(1, survivors.size)
        assertEquals(2, consumed.single().fromValue)
        assertEquals(4, survivors.single().toValue)
        assertEquals(0, survivors.single().toCol)
        assertEquals(1, result.mergedIds.size)
        assertFalse(consumed.single().id in result.state.tiles.map { it.id })
        assertTrue(result.state.tiles.map { it.id }.contains(survivors.single().id))
    }

    @Test
    fun noOpMoveDoesNotSpawnOrAdvanceUndo() {
        val engine = GameEngine(ExplodingRandom)
        val start = engine.fromGrid(
            parse(
                "2 4 8 16",
                "32 64 128 256",
                "0 0 0 0",
                "0 0 0 0",
            ),
            score = 12,
            bestScore = 40,
        )
        assertFalse(start.isGameOver)

        val left = engine.move(start, Direction.LEFT)
        assertFalse(left.changed)
        assertSame(start, left.state)
        assertNull(left.spawned)
        assertEquals(0, left.scoreGained)
        assertFalse(left.state.canUndo)
        assertEquals(12, left.state.score)
        assertEquals(start.tiles, left.state.tiles)

        val up = engine.move(start, Direction.UP)
        assertFalse(up.changed)
        assertSame(start, up.state)

        val packedRight = engine.fromGrid(
            parse(
                "0 0 0 2",
                "0 0 0 4",
                "0 0 0 8",
                "0 0 0 16",
            ),
        )
        val right = engine.move(packedRight, Direction.RIGHT)
        assertFalse(right.changed)
        assertSame(packedRight, right.state)

        val snapshot = Snapshot(
            tiles = start.tiles,
            score = 3,
            hasWon = false,
            winCelebrationPending = false,
            nextId = 99L,
        )
        val withUndo = start.copy(undo = snapshot)
        val ignored = engine.move(withUndo, Direction.LEFT)
        assertFalse(ignored.changed)
        assertSame(withUndo, ignored.state)
        assertEquals(snapshot, ignored.state.undo)
    }

    @Test
    fun scoreAccumulationAndBestScore() {
        val small = move(
            rows = row("2 2 0 0"),
            direction = Direction.LEFT,
            spawnIndex = 10,
            startScore = 20,
            bestScore = 50,
        )
        assertEquals(4, small.scoreGained)
        assertEquals(24, small.state.score)
        assertEquals(50, small.state.bestScore)

        val raised = move(
            rows = row("8 8 0 0"),
            direction = Direction.LEFT,
            spawnIndex = 10,
            startScore = 90,
            bestScore = 100,
        )
        assertEquals(16, raised.scoreGained)
        assertEquals(106, raised.state.score)
        assertEquals(106, raised.state.bestScore)

        val engine = GameEngine(ScriptedRandom(listOf(0, 1, 0, 3)))
        val first = engine.fromGrid(parse(row("2 2 2 2")), score = 0, bestScore = 0)
        val afterFirst = engine.move(first, Direction.LEFT)
        assertEquals(8, afterFirst.state.score)
        assertEquals(8, afterFirst.state.bestScore)
        val afterSecond = engine.move(afterFirst.state, Direction.LEFT)
        assertTrue(afterSecond.changed)
        assertEquals(afterFirst.state.score + afterSecond.scoreGained, afterSecond.state.score)
        assertEquals(afterSecond.state.score, afterSecond.state.bestScore)
    }

    @Test
    fun undoRestoresBoardAndScoreWithoutLoweringBest() {
        val engine = GameEngine(ScriptedRandom(listOf(10, 1)))
        val start = engine.fromGrid(
            parse(row("8 8 0 0")),
            score = 90,
            bestScore = 100,
        )
        val moved = engine.move(start, Direction.LEFT)
        assertEquals(106, moved.state.score)
        assertEquals(106, moved.state.bestScore)
        assertTrue(moved.state.canUndo)
        assertEquals(listOf(16, 0, 0, 0), gridWithoutSpawn(moved)[0])

        val undone = engine.undo(moved.state)
        assertEquals(start.tiles, undone.tiles)
        assertEquals(90, undone.score)
        assertEquals(106, undone.bestScore)
        assertFalse(undone.canUndo)
        assertFalse(undone.isGameOver)
        assertEquals(start.nextId, undone.nextId)

        val secondUndo = engine.undo(undone)
        assertSame(undone, secondUndo)
    }

    @Test
    fun winDetectionContinueAndUndo() {
        val engine = GameEngine(ScriptedRandom(listOf(0, 1, 0, 1, 0, 1)))
        val start = engine.fromGrid(
            parse(
                "1024 1024 0 0",
                "0 0 0 0",
                "0 0 0 0",
                "0 0 0 0",
            ),
        )
        val won = engine.move(start, Direction.LEFT)
        assertTrue(won.changed)
        assertEquals(2048, won.scoreGained)
        assertEquals(2048, won.state.score)
        assertEquals(2048, won.state.bestScore)
        assertEquals(2048, won.state.grid()[0][0])
        assertTrue(won.state.hasWon)
        assertTrue(won.state.winCelebrationPending)
        assertFalse(won.state.isGameOver)

        val stillPending = engine.move(won.state, Direction.RIGHT)
        assertTrue(stillPending.state.hasWon)
        assertTrue(stillPending.state.winCelebrationPending)

        val continued = engine.acknowledgeWin(won.state)
        assertTrue(continued.hasWon)
        assertFalse(continued.winCelebrationPending)
        assertEquals(won.state.tiles, continued.tiles)

        val afterContinue = engine.move(continued, Direction.RIGHT)
        assertTrue(afterContinue.changed)
        assertTrue(afterContinue.state.hasWon)
        assertFalse(afterContinue.state.winCelebrationPending)
        assertTrue(afterContinue.state.tiles.any { it.value == 2048 })

        val undoneWin = engine.undo(won.state)
        assertFalse(undoneWin.hasWon)
        assertFalse(undoneWin.winCelebrationPending)
        assertEquals(start.tiles, undoneWin.tiles)
        assertEquals(0, undoneWin.score)
        assertEquals(2048, undoneWin.bestScore)

        val backOneStep = engine.undo(afterContinue.state)
        assertEquals(continued.tiles, backOneStep.tiles)
        assertEquals(continued.score, backOneStep.score)
        assertTrue(backOneStep.hasWon)
        assertFalse(backOneStep.winCelebrationPending)
    }

    @Test
    fun reaching4096AfterTheWinDoesNotCelebrateAgain() {
        val engine = GameEngine(ScriptedRandom(listOf(0, 5)))
        val start = engine.fromGrid(
            parse(
                "2048 2048 0 0",
                "0 0 0 0",
                "0 0 0 0",
                "0 0 0 0",
            ),
            score = 5000,
            bestScore = 5000,
            hasWon = true,
            winCelebrationPending = false,
        )
        val moved = engine.move(start, Direction.LEFT)
        assertEquals(4096, gridWithoutSpawn(moved)[0][0])
        assertEquals(4096, moved.scoreGained)
        assertTrue(moved.state.hasWon)
        assertFalse(moved.state.winCelebrationPending)
    }

    @Test
    fun fullBoardWithAMergeIsNotGameOver() {
        val rows = parse(
            "2 2 8 16",
            "32 64 128 256",
            "512 1024 4 8",
            "16 32 64 128",
        )
        val engine = GameEngine(ScriptedRandom(listOf(0, 1)))
        val start = engine.fromGrid(rows)
        assertFalse(start.isGameOver)
        assertEquals(16, start.tiles.size)

        val moved = engine.move(start, Direction.LEFT)
        assertTrue(moved.changed)
        assertEquals(listOf(4, 8, 16, 0), gridWithoutSpawn(moved)[0])
        assertEquals(4, moved.scoreGained)
        assertTrue(moved.state.isGameOver)
        assertEquals(16, moved.state.tiles.size)
    }

    @Test
    fun manyMergesLeaveRoomSoTheBoardIsNotOver() {
        val result = move(
            rows = listOf(
                "2 2 4 4",
                "8 8 16 16",
                "32 32 64 64",
                "128 128 256 256",
            ),
            direction = Direction.LEFT,
            expected = listOf(
                "4 8 0 0",
                "16 32 0 0",
                "64 128 0 0",
                "256 512 0 0",
            ),
            scoreGained = 1020,
            spawnIndex = 0,
        )
        assertFalse(result.state.isGameOver)
        assertFalse(result.state.hasWon)
        assertTrue(result.state.tiles.size < 16)
    }

    @Test
    fun trueGameOverIsDetectedAndBlocksFurtherMoves() {
        val stuck = parse(
            "2 4 8 16",
            "32 64 128 256",
            "512 1024 2 4",
            "8 16 32 64",
        )
        val engine = GameEngine(ExplodingRandom)
        val start = engine.fromGrid(stuck)
        assertTrue(start.isGameOver)
        assertEquals(16, start.tiles.size)
        val blocked = engine.move(start, Direction.LEFT)
        assertFalse(blocked.changed)
        assertSame(start, blocked.state)
        assertEquals(start.tiles, engine.move(start, Direction.DOWN).state.tiles)
    }

    @Test
    fun fillingTheLastCellWithoutAMergeEndsTheGame() {
        val engine = GameEngine(ScriptedRandom(listOf(0, 1)))
        val start = engine.fromGrid(
            parse(
                "2 4 8 16",
                "32 64 128 256",
                "512 1024 2 4",
                "8 16 32 0",
            ),
        )
        assertFalse(start.isGameOver)
        val moved = engine.move(start, Direction.RIGHT)
        assertTrue(moved.changed)
        assertEquals(0, moved.scoreGained)
        assertNotNull(moved.spawned)
        assertEquals(2, moved.spawned?.value)
        assertEquals(3, moved.spawned?.row)
        assertEquals(0, moved.spawned?.col)
        assertTrue(moved.state.isGameOver)
        assertEquals(16, moved.state.tiles.size)

        val blocked = GameEngine(ExplodingRandom).move(moved.state, Direction.LEFT)
        assertFalse(blocked.changed)
        assertSame(moved.state, blocked.state)
    }

    @Test
    fun newGameSpawnsTwoTilesAndKeepsBestScore() {
        val foursAndTwos = GameEngine(ScriptedRandom(listOf(0, 0, 0, 5)))
        val game = foursAndTwos.newGame(bestScore = 80)
        assertEquals(2, game.tiles.size)
        assertEquals(4, game.grid()[0][0])
        assertEquals(2, game.grid()[0][1])
        assertEquals(0, game.score)
        assertEquals(80, game.bestScore)
        assertFalse(game.hasWon)
        assertFalse(game.winCelebrationPending)
        assertFalse(game.isGameOver)
        assertFalse(game.canUndo)
        assertEquals(setOf(1L, 2L), game.tiles.map { it.id }.toSet())

        val bothTwos = GameEngine(ScriptedRandom(listOf(5, 2, 0, 9)))
        val second = bothTwos.newGame()
        assertEquals(2, second.tiles.count { it.value == 2 })
        assertTrue(second.tiles.all { it.value == 2 || it.value == 4 })
        val positions = second.tiles.map { it.row to it.col }.toSet()
        assertEquals(2, positions.size)
    }

    @Test
    fun spawnUsesOnlyAnEmptyCellAndTheRequestedOdds() {
        val four = move(
            rows = row("0 0 0 2"),
            direction = Direction.LEFT,
            expected = row("2 0 0 0"),
            scoreGained = 0,
            spawnIndex = 0,
            spawnRoll = 0,
        )
        assertEquals(4, four.spawned?.value)
        assertEquals(0, four.spawned?.row)
        assertEquals(1, four.spawned?.col)
        assertTrue(four.state.tiles.none { it.row == 0 && it.col == 0 && it.value != 2 })

        val two = move(
            rows = row("0 0 0 2"),
            direction = Direction.LEFT,
            expected = row("2 0 0 0"),
            scoreGained = 0,
            spawnIndex = 3,
            spawnRoll = 7,
        )
        assertEquals(2, two.spawned?.value)
        val occupied = two.state.tiles.map { it.row to it.col }.toSet()
        assertEquals(two.state.tiles.size, occupied.size)
    }

    private fun assertSlide(
        rows: List<String>,
        direction: Direction,
        expected: List<String>,
        scoreGained: Int,
        spawnIndex: Int = 0,
        spawnRoll: Int = 1,
    ) {
        val result = move(
            rows = rows,
            direction = direction,
            expected = expected,
            scoreGained = scoreGained,
            spawnIndex = spawnIndex,
            spawnRoll = spawnRoll,
        )
        assertEquals(parse(expected), gridWithoutSpawn(result))
        assertEquals(scoreGained, result.state.score)
    }

    private fun move(
        rows: List<String>,
        direction: Direction,
        expected: List<String>? = null,
        scoreGained: Int = 0,
        spawnIndex: Int = 0,
        spawnRoll: Int = 1,
        startScore: Int = 0,
        bestScore: Int = startScore,
    ): MoveResult {
        val engine = GameEngine(ScriptedRandom(listOf(spawnIndex, spawnRoll)))
        val result = engine.move(
            engine.fromGrid(parse(rows), score = startScore, bestScore = bestScore),
            direction,
        )
        assertTrue(result.changed)
        assertNotNull(result.spawned)
        if (expected != null) {
            assertEquals(parse(expected), gridWithoutSpawn(result))
            val spawnValue = if (spawnRoll == 0) 4 else 2
            val empties = emptyCells(parse(expected))
            val cell = empties[spawnIndex]
            assertEquals(cell.first, result.spawned?.row)
            assertEquals(cell.second, result.spawned?.col)
            assertEquals(spawnValue, result.spawned?.value)
            assertEquals(startScore + scoreGained, result.state.score)
            assertEquals(maxOf(bestScore, startScore + scoreGained), result.state.bestScore)
        }
        assertTrue(result.state.tiles.map { it.id }.distinct().size == result.state.tiles.size)
        assertTrue(result.state.tiles.map { it.row to it.col }.distinct().size == result.state.tiles.size)
        return result
    }

    private fun gridWithoutSpawn(result: MoveResult): List<List<Int>> {
        val spawned = result.spawned
        return result.state.grid().mapIndexed { row, values ->
            values.mapIndexed { col, value ->
                if (spawned != null && spawned.row == row && spawned.col == col) 0 else value
            }
        }
    }

    private fun emptyCells(grid: List<List<Int>>): List<Pair<Int, Int>> = buildList {
        for (row in grid.indices) {
            for (col in grid[row].indices) {
                if (grid[row][col] == 0) add(row to col)
            }
        }
    }

    private fun parse(vararg rows: String): List<List<Int>> = parse(rows.toList())

    private fun parse(rows: List<String>): List<List<Int>> =
        rows.map { row -> row.trim().split(Regex("\\s+")).map(String::toInt) }

    private fun row(values: String): List<String> = listOf(values, "0 0 0 0", "0 0 0 0", "0 0 0 0")

    private fun column(values: String): List<String> =
        values.trim().split(Regex("\\s+")).map { "$it 0 0 0" }
}

private class ScriptedRandom(values: List<Int>) : RandomSource {
    private val queue = ArrayDeque(values)
    override fun nextInt(bound: Int): Int {
        check(queue.isNotEmpty()) { "scripted random ran out of values" }
        val value = queue.removeFirst()
        check(value in 0 until bound) { "scripted value $value is outside 0 until $bound" }
        return value
    }
}

private object ExplodingRandom : RandomSource {
    override fun nextInt(bound: Int): Int = error("spawn should not run")
}
