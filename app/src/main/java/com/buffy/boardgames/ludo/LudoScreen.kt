package com.buffy.boardgames.ludo

import android.app.Activity
import android.view.View
import com.buffy.boardgames.engine.MoveOutcome
import com.buffy.boardgames.engine.OvershootMode
import com.buffy.boardgames.ui.DiceView
import com.buffy.boardgames.ui.FeedbackManager
import com.buffy.boardgames.ui.GameChrome
import com.buffy.boardgames.ui.GameEvent
import com.buffy.boardgames.ui.GameKind
import com.buffy.boardgames.ui.RulesText
import com.buffy.boardgames.ui.SavedGame
import com.buffy.boardgames.ui.SavedGames
import com.buffy.boardgames.ui.TurnPhase
import com.buffy.boardgames.ui.TurnRunner
import com.buffy.boardgames.ui.Ui

/**
 * Plays one game of Ludo: rolling, choosing a token, animations and captures.
 * The turn loop itself belongs to [TurnRunner].
 */
class LudoScreen(
    private val activity: Activity,
    private val bots: BooleanArray,
    onMenu: () -> Unit,
    onRestart: () -> Unit,
    private val resume: SavedGame? = null
) {

    private val game = LudoGame(
        bots.size,
        resume?.state,
        midRoll = resume?.phase == TurnPhase.PICK
    )
    private val board = LudoBoardView(activity, game)
    private val dice = DiceView(activity)
    private val chrome = GameChrome(
        activity,
        "منچ",
        "قوانین منچ",
        RulesText.ludo,
        dice,
        board,
        onMenu,
        onRestart
    )

    val view: View = chrome.view

    private var movable: List<LudoMove> = emptyList()

    private val turn = TurnRunner(
        activity,
        bots,
        game,
        dice,
        chrome,
        onRoll = { value -> onRoll(value) },
        onRollStart = { board.clearMovable() },
        startPhase = resume?.phase ?: TurnPhase.ROLL
    )

    init {
        board.onTokenTap = { token -> pickToken(token) }
        restore()
        save()
    }

    /** Puts a resumed roll back on the board, waiting for its token. */
    private fun restore() {
        val saved = resume ?: return
        dice.value = saved.state.dice
        if (saved.phase != TurnPhase.PICK) return

        movable = game.legalMoves().map { it as LudoMove }
        board.setMovable(movable.map { it.token })
        chrome.setStatus(
            if (movable.size == 1) "فقط یک مهره می‌تواند حرکت کند؛ رویش بزن"
            else "یک مهره را انتخاب کن"
        )

        if (bots[game.current]) {
            view.postDelayed({
                if (turn.phase == TurnPhase.PICK && movable.isNotEmpty()) {
                    pickToken(LudoBot.choose(game, movable).token)
                }
            }, 550L)
        }
    }

    private fun onRoll(value: Int) {
        val roll = game.roll(value)

        if (roll.forfeited) {
            chrome.setStatus("سه شش پشت سر هم! نوبت از دست رفت")
            turn.passTurn(1400L) { save() }
            return
        }

        val moves = game.legalMoves().map { it as LudoMove }

        if (moves.isEmpty()) {
            chrome.setStatus(
                if (value == 6) "شش آوردی اما حرکتی ممکن نیست"
                else "با " + Ui.fa(value) + " حرکتی ممکن نیست"
            )
            turn.passTurn(1200L) { save() }
            return
        }

        movable = moves
        board.setMovable(moves.map { it.token })
        turn.phase = TurnPhase.PICK
        chrome.setStatus(
            if (moves.size == 1) "فقط یک مهره می‌تواند حرکت کند؛ رویش بزن"
            else "یک مهره را انتخاب کن"
        )
        save()

        if (bots[game.current]) {
            view.postDelayed({
                if (turn.phase == TurnPhase.PICK && movable.isNotEmpty()) {
                    pickToken(LudoBot.choose(game, movable).token)
                }
            }, 550L)
        }
    }

    private fun pickToken(token: Int) {
        if (turn.phase != TurnPhase.PICK) {
            FeedbackManager.play(activity, GameEvent.INVALID)
            return
        }

        val move = movable.firstOrNull { it.token == token }
        if (move == null) {
            FeedbackManager.play(activity, GameEvent.INVALID)
            return
        }

        turn.phase = TurnPhase.BUSY
        movable = emptyList()
        board.clearMovable()

        val player = game.current
        val points = LudoBoard.pathPoints(player, token, move.from, move.to)
        board.animateToken(player, token, points, 110L) {
            afterMove(game.applyMove(move))
        }
    }

    private fun afterMove(result: MoveOutcome) {
        board.invalidate()

        if (result.captured > 0) {
            FeedbackManager.play(activity, GameEvent.CAPTURE)
        } else {
            FeedbackManager.play(activity, GameEvent.MOVE)
        }

        if (game.winner >= 0) {
            turn.phase = TurnPhase.OVER
            SavedGames.clear(activity)
            chrome.setStatus("")
            chrome.showWin(game.winner)
            return
        }

        if (result.extraTurn) {
            chrome.setStatus(
                if (result.captured > 0) "مهره‌ی حریف زده شد! یک نوبت دیگر"
                else "شش آوردی! یک نوبت دیگر"
            )
            turn.keepTurn()
            save()
            return
        }

        chrome.setStatus("")
        turn.passTurn(650L) { save() }
    }

    private fun save() {
        SavedGames.save(
            activity,
            GameKind.LUDO,
            bots,
            OvershootMode.DEFAULT,
            turn.phase,
            game.getState()
        )
    }
}
