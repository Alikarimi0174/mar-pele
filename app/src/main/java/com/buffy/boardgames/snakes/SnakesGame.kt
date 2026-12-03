package com.buffy.boardgames.snakes

import com.buffy.boardgames.engine.EngineMarkers
import com.buffy.boardgames.engine.EngineMove
import com.buffy.boardgames.engine.EngineState
import com.buffy.boardgames.engine.GameEngine
import com.buffy.boardgames.engine.MoveOutcome
import com.buffy.boardgames.engine.OvershootMode
import com.buffy.boardgames.engine.RollOutcome

/**
 * One step of the current player's token: walk to [landed], then jump to
 * [target] when [landed] is the base of a ladder or the head of a snake.
 */
data class SnakesMove(val from: Int, val landed: Int, val target: Int) : EngineMove

/**
 * Rules of Snakes and Ladders:
 *  - roll a die and move forward along the snaking path,
 *  - ladders lift you and snakes drop you, on the same turn,
 *  - a 6 gives another roll,
 *  - landing exactly on 100 wins; a roll that would pass 100 is handled by
 *    [overshootMode].
 *
 * A screen may pass [resume] to continue a saved game after the process died.
 */
class SnakesGame(
    val playerCount: Int,
    val overshootMode: OvershootMode = OvershootMode.DEFAULT,
    resume: EngineState? = null
) : GameEngine {

    /** 0 means "not on the board yet". */
    val positions = IntArray(playerCount)

    override var current: Int = 0
        private set

    var dice: Int = 0
        private set

    var winner: Int = -1
        private set

    private var pending: SnakesMove? = null

    init {
        if (resume != null) {
            require(resume.playerCount == playerCount) { "The saved game has another player count" }
            for (player in 0 until playerCount) positions[player] = resume.progress[player][0]
            current = resume.current
            dice = resume.dice
            winner = resume.winner
        }
    }

    override fun roll(value: Int): RollOutcome {
        dice = value
        pending = null

        if (winner >= 0) return RollOutcome(value)

        val from = positions[current]
        val raw = from + value

        pending = moveFor(value)

        if (raw > SnakesBoard.LAST && overshootMode != OvershootMode.BOUNCE) {
            if (overshootMode == OvershootMode.STAY) {
                EngineMarkers.emit("OVERSHOOT_STAY from=" + from + " value=" + value)
            } else {
                EngineMarkers.emit("OVERSHOOT_EXACT from=" + from + " value=" + value)
            }
            return RollOutcome(value, blocked = true)
        }

        if (raw > SnakesBoard.LAST) {
            val newPos = SnakesBoard.LAST - (raw - SnakesBoard.LAST)
            EngineMarkers.emit(
                "OVERSHOOT_BOUNCE from=" + from + " value=" + value + " newPos=" + newPos
            )
        }

        return RollOutcome(value)
    }

    override fun legalMoves(): List<EngineMove> = listOfNotNull(pending)

    override fun applyMove(move: EngineMove): MoveOutcome {
        if (move !is SnakesMove || move != pending) {
            throw IllegalArgumentException("Snakes can only apply a move from legalMoves")
        }

        positions[current] = move.target
        pending = null
        if (move.target == SnakesBoard.LAST) winner = current

        return MoveOutcome(extraTurn = dice == 6)
    }

    override fun getState(): EngineState = EngineState(
        playerCount,
        1,
        current,
        dice,
        winner,
        positions.map { intArrayOf(it) }
    )

    override fun endTurn() {
        if (winner >= 0) return
        current = (current + 1) % playerCount
    }

    /** The move [value] would make from the current token, if it legally can. */
    private fun moveFor(value: Int): SnakesMove? {
        val from = positions[current]
        val raw = from + value

        if (raw <= SnakesBoard.LAST) {
            val jump = SnakesBoard.jump(raw)
            return SnakesMove(from, raw, if (jump > 0) jump else raw)
        }

        if (overshootMode == OvershootMode.BOUNCE) {
            val target = SnakesBoard.LAST - (raw - SnakesBoard.LAST)
            return SnakesMove(from, target, target)
        }

        return null
    }
}
