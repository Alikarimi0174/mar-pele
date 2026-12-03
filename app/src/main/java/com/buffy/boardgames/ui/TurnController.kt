package com.buffy.boardgames.ui

/** How far a roll has got in a turn. */
enum class TurnPhase { ROLL, PICK, BUSY, OVER }

/** The feedback a roll can ask for; the screen maps it to a sound. */
enum class TurnFeedback { INVALID, ROLL }

/** The dice the controller spins. */
fun interface TurnDice {
    fun spin(onValue: (Int) -> Unit)
}

/** The timer the controller waits on; delays are in milliseconds. */
fun interface TurnScheduler {
    fun schedule(delayMs: Long, action: () -> Unit)
}

/**
 * The turn loop both games share: rolling, passing and letting a computer
 * player roll on its own turn.
 *
 * It is pure Kotlin: the dice, the timer, the turn order and every visible
 * effect are handed in, so a JVM test can drive it with fakes. Screens keep the
 * game, the board and their moves; this controller owns only the phase, the
 * delays and the messages, so both games keep exactly the same rhythm.
 */
class TurnController(
    private val bots: BooleanArray,
    private val dice: TurnDice,
    private val scheduler: TurnScheduler,
    private val currentPlayer: () -> Int,
    private val endTurn: () -> Unit,
    private val onRoll: (Int) -> Unit,
    private val onRollStart: () -> Unit = {},
    private val onTurn: (player: Int, bot: Boolean) -> Unit = { _, _ -> },
    private val onStatus: (String) -> Unit = {},
    private val onFeedback: (TurnFeedback) -> Unit = {},
    startPhase: TurnPhase = TurnPhase.ROLL
) {

    /** Screens drive this while a move is picked or the game is over. */
    var phase = startPhase

    init {
        onTurn(currentPlayer(), bots[currentPlayer()])
        onStatus(READY)
        if (phase == TurnPhase.ROLL) scheduleBot()
    }

    fun tryRoll() {
        if (phase != TurnPhase.ROLL) {
            onFeedback(TurnFeedback.INVALID)
            return
        }
        phase = TurnPhase.BUSY
        onRollStart()
        onStatus(ROLLING)
        onFeedback(TurnFeedback.ROLL)
        dice.spin { value -> onRoll(value) }
    }

    /** Gives the turn to the next player after [delay], unless the game ended. */
    fun passTurn(delay: Long, onReady: () -> Unit = {}) {
        phase = TurnPhase.BUSY
        scheduler.schedule(delay) {
            if (phase == TurnPhase.OVER) return@schedule
            endTurn()
            onTurn(currentPlayer(), bots[currentPlayer()])
            phase = TurnPhase.ROLL
            onStatus(READY)
            scheduleBot()
            onReady()
        }
    }

    /** Keeps the turn for the same player, after a six or a capture. */
    fun keepTurn() {
        phase = TurnPhase.ROLL
        onTurn(currentPlayer(), bots[currentPlayer()])
        scheduleBot()
    }

    /** Lets a computer player roll on its own turn. */
    private fun scheduleBot() {
        if (!bots[currentPlayer()]) return
        scheduler.schedule(BOT_DELAY) {
            if (phase == TurnPhase.ROLL && bots[currentPlayer()]) tryRoll()
        }
    }

    companion object {
        const val READY = "تاس را بزن"
        const val ROLLING = "تاس در حال ریختن…"
        private const val BOT_DELAY = 800L
    }
}
