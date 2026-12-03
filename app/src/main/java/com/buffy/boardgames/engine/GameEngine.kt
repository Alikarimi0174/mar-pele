package com.buffy.boardgames.engine

/** A move the current player may apply; each game defines its own kind. */
interface EngineMove

/**
 * What a dice roll produced besides its value.
 *
 * [forfeited] is true when the roll loses the turn (three sixes in a row) and
 * [blocked] is true when the roll cannot be played at all, such as an overshoot
 * in the stay and exact modes of Snakes and Ladders.
 */
class RollOutcome(
    val dice: Int,
    val forfeited: Boolean = false,
    val blocked: Boolean = false
)

/** What applying a move changed, in the terms the screens need. */
class MoveOutcome(
    val captured: Int = 0,
    val extraTurn: Boolean = false
)

/**
 * A read-only snapshot of the public game state.
 *
 * Both games describe their tokens the same way: [progress] is indexed by
 * player and then by token. Snakes and Ladders has one token per player.
 */
class EngineState(
    val playerCount: Int,
    val tokensPerPlayer: Int,
    val current: Int,
    val dice: Int,
    val winner: Int,
    val progress: List<IntArray>
) {

    /** The state as text, so a game can resume after its process died. */
    fun encode(): String {
        val rows = progress.joinToString(";") { row -> row.joinToString(",") }
        return "$VERSION|$playerCount|$tokensPerPlayer|$current|$dice|$winner|$rows"
    }

    companion object {

        /**
         * Bumped whenever [encode]'s fields change. A save from another version
         * is then rejected instead of being read as if it were current.
         */
        const val VERSION = 1

        /**
         * Reads [encode]'s text. Garbage, and text written by another app
         * version, is rejected with an exception, so the caller can clear the
         * save and tell the player why the game cannot continue.
         */
        fun decode(text: String): EngineState {
            val fields = text.split("|")
            require(fields.firstOrNull() == VERSION.toString()) {
                "Unsupported saved state version: ${fields.firstOrNull() ?: "none"}"
            }
            require(fields.size == 7) { "A saved state needs seven fields" }

            val playerCount = fields[1].toInt()
            val rows = fields[6].split(";")
            require(rows.size == playerCount) { "A saved state has one row per player" }

            return EngineState(
                playerCount,
                fields[2].toInt(),
                fields[3].toInt(),
                fields[4].toInt(),
                fields[5].toInt(),
                rows.map { row -> row.split(",").map { it.toInt() }.toIntArray() }
            )
        }
    }
}

/**
 * The pure rules of a board game, with no Android dependencies so it can be
 * tested on the JVM.
 *
 * A turn is [roll], then [legalMoves], then [applyMove] for one of the returned
 * moves. [getState] always describes the current position and is what the views
 * render.
 */
interface GameEngine {

    /** The player whose turn it is, as an index into the seats. */
    val current: Int

    /** Rolls for the current player and decides what that roll allows. */
    fun roll(value: Int): RollOutcome

    /** The moves the current player may apply for the latest roll. */
    fun legalMoves(): List<EngineMove>

    /** Applies one move from [legalMoves]. */
    fun applyMove(move: EngineMove): MoveOutcome

    /** The public state, for rendering and for tests. */
    fun getState(): EngineState

    /** Gives the turn to the next player. */
    fun endTurn()
}
