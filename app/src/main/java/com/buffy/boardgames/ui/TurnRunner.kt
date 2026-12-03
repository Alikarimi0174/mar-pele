package com.buffy.boardgames.ui

import android.app.Activity
import com.buffy.boardgames.engine.GameEngine

/**
 * Wires the pure [TurnController] to the screen's dice, chrome and sounds.
 *
 * The turn logic itself lives in the controller, which a JVM test drives with
 * fakes; this class only supplies the Android side.
 */
class TurnRunner(
    activity: Activity,
    bots: BooleanArray,
    game: GameEngine,
    dice: DiceView,
    chrome: GameChrome,
    onRoll: (Int) -> Unit,
    onRollStart: () -> Unit = {},
    startPhase: TurnPhase = TurnPhase.ROLL
) {

    private val controller = TurnController(
        bots,
        dice = { onValue -> dice.spin(onValue) },
        scheduler = { delay, action -> chrome.view.postDelayed(action, delay) },
        currentPlayer = { game.current },
        endTurn = { game.endTurn() },
        onRoll = onRoll,
        onRollStart = onRollStart,
        onTurn = { player, bot -> chrome.showTurn(player, bot) },
        onStatus = { text -> chrome.setStatus(text) },
        onFeedback = { feedback ->
            val event = if (feedback == TurnFeedback.INVALID) GameEvent.INVALID else GameEvent.ROLL
            FeedbackManager.play(activity, event)
        },
        startPhase = startPhase
    )

    var phase: TurnPhase
        get() = controller.phase
        set(value) {
            controller.phase = value
        }

    init {
        dice.setOnClickListener { controller.tryRoll() }
        dice.value = 6
    }

    fun tryRoll() {
        controller.tryRoll()
    }

    fun passTurn(delay: Long, onReady: () -> Unit = {}) {
        controller.passTurn(delay, onReady)
    }

    fun keepTurn() {
        controller.keepTurn()
    }

    companion object {
        const val READY = TurnController.READY
    }
}
