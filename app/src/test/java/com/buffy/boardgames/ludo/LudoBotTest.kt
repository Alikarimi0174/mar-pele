package com.buffy.boardgames.ludo

import org.junit.Assert.assertEquals
import org.junit.Test

/** JVM tests for the move the computer picks, with no emulator needed. */
class LudoBotTest {

    private fun gameWithOpponentOn(targetProgress: Int): LudoGame {
        val game = LudoGame(2)
        // Place a green token on the same track cell the red token would land on.
        game.progress[1][0] = ((targetProgress - 14) % LudoBoard.TRACK_SIZE + LudoBoard.TRACK_SIZE) % LudoBoard.TRACK_SIZE + 1
        return game
    }

    @Test
    fun farthestTrackTokenWinsWhenNothingElseApplies() {
        val game = LudoGame(2)
        val moves = listOf(LudoMove(0, 1, 3), LudoMove(1, 1, 5))

        assertEquals(1, LudoBot.choose(game, moves).token)
    }

    @Test
    fun leavingTheYardBeatsStayingOnTrack() {
        val game = LudoGame(2)
        val moves = listOf(LudoMove(0, 0, 1), LudoMove(1, 2, 2))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }

    @Test
    fun enteringTheHomeColumnBeatsTrackMoves() {
        val game = LudoGame(2)
        val moves = listOf(LudoMove(0, 51, 52), LudoMove(1, 1, 51))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }

    @Test
    fun finishingBeatsEnteringTheHomeColumn() {
        val game = LudoGame(2)
        val moves = listOf(LudoMove(0, 56, 57), LudoMove(1, 51, 52))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }

    @Test
    fun captureBeatsAPlainTrackMove() {
        val game = gameWithOpponentOn(10)
        val moves = listOf(LudoMove(0, 9, 10), LudoMove(1, 1, 9))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }

    @Test
    fun captureBeatsTheHomeColumnWhenFarEnough() {
        val game = gameWithOpponentOn(40)
        val moves = listOf(LudoMove(0, 39, 40), LudoMove(1, 51, 52))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }

    @Test
    fun finishingBeatsACapture() {
        val game = gameWithOpponentOn(51)
        val moves = listOf(LudoMove(0, 56, 57), LudoMove(1, 50, 51))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }

    @Test
    fun tieKeepsTheFirstMove() {
        val game = LudoGame(2)
        val moves = listOf(LudoMove(0, 1, 5), LudoMove(1, 1, 5))

        assertEquals(0, LudoBot.choose(game, moves).token)
    }
}
