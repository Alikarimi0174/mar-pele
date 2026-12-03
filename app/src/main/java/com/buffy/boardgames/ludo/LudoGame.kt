package com.buffy.boardgames.ludo

import com.buffy.boardgames.engine.EngineMarkers
import com.buffy.boardgames.engine.EngineMove
import com.buffy.boardgames.engine.EngineState
import com.buffy.boardgames.engine.GameEngine
import com.buffy.boardgames.engine.MoveOutcome
import com.buffy.boardgames.engine.RollOutcome

data class LudoMove(val token: Int, val from: Int, val to: Int) : EngineMove

/**
 * Rules of Ludo:
 *  - a 6 is needed to leave the yard,
 *  - a 6 or a capture gives another roll,
 *  - three 6s in a row forfeit the turn,
 *  - tokens travel clockwise and must land exactly in the home column and
 *    exactly on the centre to finish,
 *  - safe squares never allow a capture,
 *  - blockades are disabled in this version, so two tokens of one player stop
 *    nobody and opponent tokens can be passed,
 *  - landing on an opponent's single token sends it back to its yard.
 *
 * A screen may pass [resume] to continue a saved game after the process died.
 * [midRoll] re-derives the pending moves, so a roll that was waiting for a
 * token to be picked resumes exactly where it stopped.
 */
class LudoGame(
    val playerCount: Int,
    resume: EngineState? = null,
    midRoll: Boolean = false
) : GameEngine {

    /** progress[player][token] as described in [LudoBoard]. */
    val progress: Array<IntArray> = Array(playerCount) { IntArray(LudoBoard.TOKENS) }

    override var current: Int = 0
        private set

    var dice: Int = 0
        private set

    var winner: Int = -1
        private set

    private var sixStreak: Int = 0
    private var pendingMoves: List<LudoMove> = emptyList()

    init {
        if (resume != null) {
            require(resume.playerCount == playerCount) { "The saved game has another player count" }
            for (player in 0 until playerCount) {
                for (token in 0 until LudoBoard.TOKENS) {
                    progress[player][token] = resume.progress[player][token]
                }
            }
            current = resume.current
            dice = resume.dice
            winner = resume.winner
            pendingMoves = if (midRoll) findMoves(dice) else emptyList()
        }
    }

    override fun roll(value: Int): RollOutcome {
        dice = value
        pendingMoves = emptyList()

        if (winner >= 0) return RollOutcome(value)

        if (value == 6) sixStreak++ else sixStreak = 0

        if (sixStreak == 3) {
            EngineMarkers.emit("THREE_SIXES player=" + current)
            return RollOutcome(value, forfeited = true)
        }

        pendingMoves = findMoves(value)
        if (pendingMoves.isEmpty()) {
            EngineMarkers.emit("NO_LEGAL_MOVE player=" + current + " value=" + value)
        }
        return RollOutcome(value)
    }

    override fun legalMoves(): List<EngineMove> = pendingMoves

    override fun applyMove(move: EngineMove): MoveOutcome {
        if (move !is LudoMove || !pendingMoves.contains(move)) {
            throw IllegalArgumentException("Ludo can only apply a move from legalMoves")
        }

        val player = current
        progress[player][move.token] = move.to

        val captured = captureOn(player, move.to, move.token)

        var atHome = 0
        for (token in 0 until LudoBoard.TOKENS) {
            if (progress[player][token] == LudoBoard.HOME_PROGRESS) atHome++
        }
        if (atHome == LudoBoard.TOKENS) winner = player

        pendingMoves = emptyList()
        return MoveOutcome(captured, dice == 6 || captured > 0)
    }

    override fun getState(): EngineState =
        EngineState(playerCount, LudoBoard.TOKENS, current, dice, winner, progress.toList())

    override fun endTurn() {
        sixStreak = 0
        dice = 0
        pendingMoves = emptyList()
        current = (current + 1) % playerCount
    }

    /** Sends home every opponent token on the landing square, and returns how many. */
    private fun captureOn(player: Int, to: Int, token: Int): Int {
        if (to < 1 || to > LudoBoard.LAST_TRACK) return 0

        val cellIndex = LudoBoard.trackIndex(player, to)
        val enemies = enemiesAt(cellIndex, player)

        if (LudoBoard.isSafe(cellIndex)) {
            if (enemies > 0) {
                EngineMarkers.emit(
                    "SAFE_SQUARE_IGNORED_CAPTURE cell=" + cellIndex + " player=" + player
                )
            }
            return 0
        }

        // A token may share a square with its own tokens, so nothing is captured there.
        if (ownAt(cellIndex, player, token) > 0) return 0

        var captured = 0
        for (other in 0 until playerCount) {
            if (other == player) continue
            for (otherToken in 0 until LudoBoard.TOKENS) {
                val value = progress[other][otherToken]
                if (value < 1 || value > LudoBoard.LAST_TRACK) continue
                if (LudoBoard.trackIndex(other, value) != cellIndex) continue

                progress[other][otherToken] = 0
                captured++
                EngineMarkers.emit(
                    "CAPTURE_RESET color=" + LudoBoard.COLOR_NAMES[other] +
                        " tokenId=" + otherToken
                )
            }
        }
        return captured
    }

    private fun findMoves(value: Int): List<LudoMove> {
        val moves = ArrayList<LudoMove>()
        if (winner >= 0) return moves

        for (token in 0 until LudoBoard.TOKENS) {
            val from = progress[current][token]
            if (from >= LudoBoard.HOME_PROGRESS) continue
            if (!canMove(from, value)) continue
            moves.add(LudoMove(token, from, if (from == 0) 1 else from + value))
        }
        return moves
    }

    /** A token may move when it can enter the board or land within its lane. */
    private fun canMove(from: Int, value: Int): Boolean {
        if (from == 0) return value == 6
        return from + value <= LudoBoard.HOME_PROGRESS
    }

    private fun enemiesAt(cellIndex: Int, player: Int): Int {
        var count = 0
        for (other in 0 until playerCount) {
            if (other == player) continue
            for (token in 0 until LudoBoard.TOKENS) {
                val value = progress[other][token]
                if (value < 1 || value > LudoBoard.LAST_TRACK) continue
                if (LudoBoard.trackIndex(other, value) == cellIndex) count++
            }
        }
        return count
    }

    private fun ownAt(cellIndex: Int, player: Int, excludeToken: Int): Int {
        var count = 0
        for (token in 0 until LudoBoard.TOKENS) {
            if (token == excludeToken) continue
            val value = progress[player][token]
            if (value < 1 || value > LudoBoard.LAST_TRACK) continue
            if (LudoBoard.trackIndex(player, value) == cellIndex) count++
        }
        return count
    }
}
