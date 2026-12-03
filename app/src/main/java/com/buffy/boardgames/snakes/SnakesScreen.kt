package com.buffy.boardgames.snakes

import android.app.Activity
import android.view.View
import com.buffy.boardgames.engine.OvershootMode
import com.buffy.boardgames.ui.DiceView
import com.buffy.boardgames.ui.FeedbackManager
import com.buffy.boardgames.ui.GameChrome
import com.buffy.boardgames.ui.GameEvent
import com.buffy.boardgames.ui.GameKind
import com.buffy.boardgames.ui.GameSettings
import com.buffy.boardgames.ui.RulesText
import com.buffy.boardgames.ui.SavedGame
import com.buffy.boardgames.ui.SavedGames
import com.buffy.boardgames.ui.TurnPhase
import com.buffy.boardgames.ui.TurnRunner

private const val JUMP_PAUSE = 250L

/**
 * Plays one game of Snakes and Ladders: rolling, walking, ladder and snake jumps.
 * The turn loop itself belongs to [TurnRunner].
 */
class SnakesScreen(
    private val activity: Activity,
    private val bots: BooleanArray,
    onMenu: () -> Unit,
    onRestart: () -> Unit,
    private val resume: SavedGame? = null
) {

    private val game = SnakesGame(
        bots.size,
        resume?.overshoot ?: GameSettings.overshootMode(activity),
        resume?.state
    )
    private val board = SnakesBoardView(activity, game)
    private val dice = DiceView(activity)
    private val chrome = GameChrome(
        activity,
        "مار و پله",
        "قوانین مار و پله",
        RulesText.snakes,
        dice,
        board,
        onMenu,
        onRestart
    )

    val view: View = chrome.view

    private val turn = TurnRunner(
        activity,
        bots,
        game,
        dice,
        chrome,
        { value -> onRoll(value) },
        startPhase = resume?.phase ?: TurnPhase.ROLL
    )

    init {
        if (resume != null) dice.value = resume.state.dice
        save()
    }

    private fun onRoll(value: Int) {
        val player = game.current
        val roll = game.roll(value)
        val moves = game.legalMoves()

        if (moves.isEmpty()) {
            chrome.setStatus(overshootText())
            FeedbackManager.play(activity, GameEvent.INVALID)
            view.postDelayed({
                if (roll.dice == 6) {
                    chrome.setStatus("شش آوردی! یک نوبت دیگر")
                    turn.keepTurn()
                    save()
                } else {
                    turn.passTurn(600L) { save() }
                }
            }, 900L)
            return
        }

        val move = moves[0] as SnakesMove

        if (move.from + value > SnakesBoard.LAST) {
            chrome.setStatus("برگشت به عقب؛ از ۱۰۰ برگشتی")
        }

        val points = ArrayList<SnakesBoard.Pos>()
        points.add(SnakesBoard.tokenPos(player, move.from))
        var square = if (move.from <= 0) 1 else move.from + 1
        while (square <= move.landed) {
            points.add(SnakesBoard.cellPos(square))
            square++
        }

        board.animateToken(player, points, 120L) { afterWalk(player, move) }
    }

    private fun afterWalk(player: Int, move: SnakesMove) {
        if (move.target == move.landed) {
            applyMove(move)
            return
        }

        val up = move.target > move.landed
        chrome.setStatus(if (up) "پله! بالا رفتی" else "مار! پایین آمدی")
        FeedbackManager.play(activity, if (up) GameEvent.LADDER else GameEvent.SNAKE)

        val jump = listOf(
            SnakesBoard.cellPos(move.landed),
            SnakesBoard.cellPos(move.target)
        )
        // A short pause keeps the ladder or snake jump readable.
        view.postDelayed({
            board.animateToken(player, jump, 380L) { applyMove(move) }
        }, JUMP_PAUSE)
    }

    private fun applyMove(move: SnakesMove) {
        val result = game.applyMove(move)
        board.invalidate()
        FeedbackManager.play(activity, GameEvent.MOVE)

        if (game.winner >= 0) {
            turn.phase = TurnPhase.OVER
            SavedGames.clear(activity)
            chrome.setStatus("")
            chrome.showWin(game.winner)
            return
        }

        if (result.extraTurn) {
            chrome.setStatus("شش آوردی! یک نوبت دیگر")
            turn.keepTurn()
            save()
            return
        }

        turn.passTurn(600L) { save() }
    }

    private fun overshootText(): String {
        if (game.overshootMode == OvershootMode.EXACT) {
            return "بیشتر از ۱۰۰ شد؛ با این عدد نمی‌توانی حرکت کنی"
        }
        return "بیشتر از ۱۰۰ شد؛ سر جایت می‌مانی"
    }

    private fun save() {
        SavedGames.save(
            activity,
            GameKind.SNAKES,
            bots,
            game.overshootMode,
            turn.phase,
            game.getState()
        )
    }
}
