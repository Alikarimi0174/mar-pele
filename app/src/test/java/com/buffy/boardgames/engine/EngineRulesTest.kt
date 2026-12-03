package com.buffy.boardgames.engine

import com.buffy.boardgames.ludo.LudoGame
import com.buffy.boardgames.ludo.LudoMove
import com.buffy.boardgames.snakes.SnakesGame
import com.buffy.boardgames.snakes.SnakesMove
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** JVM tests for the pure rules of both games, with no emulator needed. */
class EngineRulesTest {

    private val markers = ArrayList<String>()

    @Before
    fun listen() {
        EngineMarkers.install { marker -> markers.add(marker) }
    }

    @After
    fun stop() {
        EngineMarkers.install(null)
    }

    private fun snakes(mode: OvershootMode, at: Int): SnakesGame {
        val game = SnakesGame(1, mode)
        game.positions[0] = at
        return game
    }

    // Snakes and Ladders

    @Test
    fun stayKeepsTheTokenInPlace() {
        val game = snakes(OvershootMode.STAY, 97)
        val roll = game.roll(5)

        assertTrue(roll.blocked)
        assertTrue(game.legalMoves().isEmpty())
        assertEquals(97, game.positions[0])
        assertTrue(markers.contains("OVERSHOOT_STAY from=97 value=5"))
    }

    @Test
    fun exactCannotMove() {
        val game = snakes(OvershootMode.EXACT, 97)
        val roll = game.roll(5)

        assertTrue(roll.blocked)
        assertTrue(game.legalMoves().isEmpty())
        assertEquals(97, game.positions[0])
        assertTrue(markers.contains("OVERSHOOT_EXACT from=97 value=5"))
    }

    @Test
    fun bounceBacksUpTo98() {
        val game = snakes(OvershootMode.BOUNCE, 97)
        val roll = game.roll(5)

        assertFalse(roll.blocked)
        val move = game.legalMoves().single() as SnakesMove
        assertEquals(98, move.target)

        game.applyMove(move)
        assertEquals(98, game.positions[0])
        assertTrue(markers.contains("OVERSHOOT_BOUNCE from=97 value=5 newPos=98"))
    }

    @Test
    fun ladderLiftsAndSnakeDrops() {
        val ladder = snakes(OvershootMode.STAY, 3)
        ladder.roll(1)
        val up = ladder.legalMoves().single() as SnakesMove
        assertEquals(4, up.landed)
        assertEquals(14, up.target)

        val snake = snakes(OvershootMode.STAY, 15)
        snake.roll(1)
        val down = snake.legalMoves().single() as SnakesMove
        assertEquals(16, down.landed)
        assertEquals(6, down.target)
    }

    @Test
    fun sixGivesAnotherTurn() {
        val game = snakes(OvershootMode.STAY, 0)
        assertTrue(game.legalMoves().isEmpty())

        game.roll(6)
        val applied = game.applyMove(game.legalMoves().single())

        assertTrue(applied.extraTurn)
        assertEquals(6, game.positions[0])
    }

    @Test
    fun snakesStateTextRoundTrips() {
        val game = snakes(OvershootMode.STAY, 41)
        game.roll(6)
        game.applyMove(game.legalMoves().single())

        val resumed = SnakesGame(
            1,
            OvershootMode.STAY,
            EngineState.decode(game.getState().encode())
        )

        assertEquals(game.getState().current, resumed.getState().current)
        assertEquals(26, resumed.positions[0])
        assertEquals(6, resumed.getState().dice)
    }

    @Test
    fun resumedSnakesGameStartsFromItsTurn() {
        val game = snakes(OvershootMode.STAY, 3)
        game.roll(2)
        game.applyMove(game.legalMoves().single())

        val resumed = SnakesGame(1, OvershootMode.STAY, game.getState())

        assertEquals(5, resumed.positions[0])
        assertEquals(2, resumed.getState().dice)
        assertTrue(resumed.legalMoves().isEmpty())
    }

    @Test
    fun ludoStateTextRoundTrips() {
        val game = LudoGame(2)
        game.roll(6)
        game.applyMove(tokenMove(game, 0, 1))

        val resumed = LudoGame(2, EngineState.decode(game.getState().encode()))

        assertEquals(game.getState().current, resumed.getState().current)
        assertEquals(1, resumed.getState().progress[0][0])
    }

    @Test
    fun resumedLudoGameKeepsThePendingRoll() {
        val game = LudoGame(1)
        game.roll(6)

        val rolled = LudoGame(1, game.getState(), midRoll = true)
        val move = rolled.legalMoves().map { it as LudoMove }.first()
        assertEquals(1, move.to)

        rolled.applyMove(move)
        assertEquals(1, rolled.getState().progress[0][0])

        val betweenTurns = LudoGame(1, game.getState())
        assertTrue(betweenTurns.legalMoves().isEmpty())
    }

    @Test
    fun staleSnakesMoveIsRejected() {
        val game = snakes(OvershootMode.STAY, 0)
        game.roll(1)
        val move = game.legalMoves().single()
        game.applyMove(move)
        assertEquals(1, game.positions[0])

        assertThrows(IllegalArgumentException::class.java) { game.applyMove(move) }
        assertEquals(1, game.positions[0])
    }

    @Test
    fun unlistedSnakesMoveIsRejected() {
        val game = snakes(OvershootMode.STAY, 0)
        game.roll(1)

        assertThrows(IllegalArgumentException::class.java) {
            game.applyMove(SnakesMove(0, 1, 5))
        }
        assertEquals(0, game.positions[0])
    }

    @Test
    fun stateReportsTheBoard() {
        val game = snakes(OvershootMode.DEFAULT, 0)
        game.roll(1)
        game.applyMove(game.legalMoves().single())

        val state = game.getState()
        assertEquals(1, state.playerCount)
        assertEquals(1, state.tokensPerPlayer)
        assertEquals(1, state.progress[0][0])
    }

    // Ludo

    private fun tokenMove(game: LudoGame, token: Int, to: Int): LudoMove =
        game.legalMoves().map { it as LudoMove }.first { it.token == token && it.to == to }

    @Test
    fun captureResetsTheOpponent() {
        val game = LudoGame(2)
        game.roll(6)
        game.applyMove(tokenMove(game, 0, 1))

        // A green token waits on the cell the red token lands on next.
        game.progress[1][0] = 41

        game.roll(1)
        val outcome = game.applyMove(tokenMove(game, 0, 2))

        assertEquals(1, outcome.captured)
        assertEquals(0, game.progress[1][0])
        assertTrue(markers.contains("CAPTURE_RESET color=GREEN tokenId=0"))
    }

    @Test
    fun safeSquareIgnoresTheCapture() {
        val game = LudoGame(2)
        game.progress[1][0] = 40 // on cell 0, the red start square

        game.roll(6)
        val outcome = game.applyMove(tokenMove(game, 0, 1))

        assertEquals(0, outcome.captured)
        assertEquals(40, game.progress[1][0])
        assertTrue(markers.any { it.startsWith("SAFE_SQUARE_IGNORED_CAPTURE") })
    }

    @Test
    fun noLegalMoveMarksTheTurn() {
        val game = LudoGame(1)

        game.roll(3)

        assertTrue(game.legalMoves().isEmpty())
        assertTrue(markers.contains("NO_LEGAL_MOVE player=0 value=3"))
    }

    @Test
    fun threeSixesForfeitTheTurn() {
        val game = LudoGame(1)
        game.roll(6)
        game.roll(6)
        val third = game.roll(6)

        assertTrue(third.forfeited)
        assertTrue(game.legalMoves().isEmpty())
    }

    @Test
    fun staleLudoMoveIsRejected() {
        val game = LudoGame(1)
        game.roll(6)
        val move = tokenMove(game, 0, 1)
        game.applyMove(move)
        assertEquals(1, game.progress[0][0])

        assertThrows(IllegalArgumentException::class.java) { game.applyMove(move) }
        assertEquals(1, game.progress[0][0])
    }

    @Test
    fun moveFromThePreviousRollIsRejected() {
        val game = LudoGame(1)
        game.roll(6)
        val old = tokenMove(game, 0, 1)

        game.roll(1)

        assertThrows(IllegalArgumentException::class.java) { game.applyMove(old) }
        assertEquals(0, game.progress[0][0])
    }

    @Test
    fun unlistedLudoMoveIsRejected() {
        val game = LudoGame(1)
        game.roll(3)

        assertThrows(IllegalArgumentException::class.java) {
            game.applyMove(LudoMove(0, 0, 1))
        }
        assertEquals(0, game.progress[0][0])
    }

    @Test
    fun blockadesAreDisabled() {
        val game = LudoGame(2)
        game.progress[0][0] = 1
        game.progress[1][0] = 42 // two green tokens on cell 2...
        game.progress[1][1] = 42

        game.roll(3)

        // ...do not stop the red token from passing them.
        assertEquals(4, tokenMove(game, 0, 4).to)
    }

    @Test
    fun homeColumnNeedsTheExactRoll() {
        val game = LudoGame(1)
        game.progress[0][0] = 56

        game.roll(2)
        assertTrue(game.legalMoves().isEmpty())

        game.roll(1)
        assertEquals(57, tokenMove(game, 0, 57).to)
    }

    // Saved state versions

    @Test
    fun stateTextCarriesItsVersion() {
        val text = snakes(OvershootMode.STAY, 3).getState().encode()

        assertTrue(text.startsWith(EngineState.VERSION.toString() + "|"))
    }

    @Test
    fun stateFromAnotherVersionIsRejected() {
        val current = snakes(OvershootMode.STAY, 3).getState().encode()
        val nextVersion = (EngineState.VERSION + 1).toString() + current.substringAfter("|")

        assertThrows(IllegalArgumentException::class.java) {
            EngineState.decode(nextVersion)
        }
    }

    @Test
    fun stateWithoutAVersionIsRejected() {
        // The text a version of the app wrote before the version field existed.
        val legacy = "1|1|0|6|0|3"

        assertThrows(IllegalArgumentException::class.java) {
            EngineState.decode(legacy)
        }
    }

    @Test
    fun finishingAllFourTokensWins() {
        val game = LudoGame(1)
        for (token in 0 until 3) game.progress[0][token] = 57
        game.progress[0][3] = 56

        game.roll(1)
        game.applyMove(tokenMove(game, 3, 57))

        assertEquals(0, game.winner)
    }
}
