package com.buffy.boardgames.ui

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Shared frame for both games: menu and rules bar, turn and status labels,
 * the board area and the dice footer.
 */
class GameChrome(
    private val activity: Activity,
    title: String,
    rulesTitle: String,
    rulesBody: String,
    dice: DiceView,
    board: View,
    private val onMenu: () -> Unit,
    private val onRestart: () -> Unit
) {

    val view: LinearLayout

    private val turnLabel: TextView
    private val statusLabel: TextView

    init {
        val root = Ui.column(activity)
        root.setBackgroundColor(Ui.BG)
        root.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val top = Ui.row(activity)
        top.setPadding(
            Space.md(activity), Space.sm(activity),
            Space.md(activity), 0
        )

        val titleView = Ui.text(activity, title, 18f, Ui.ACCENT, true)
        titleView.gravity = Gravity.CENTER
        val titleParams = Ui.lpRowWeight(1f)
        titleParams.gravity = Gravity.CENTER
        titleParams.setMargins(Space.sm(activity), 0, Space.sm(activity), 0)

        top.addView(Ui.ghostButton(activity, "منو", onMenu))
        top.addView(titleView, titleParams)
        top.addView(
            Ui.ghostButton(activity, "قوانین") {
                Dialogs.rules(activity, rulesTitle, rulesBody)
            }
        )

        turnLabel = Ui.text(activity, "", 15f, Ui.TEXT, true)
        statusLabel = Ui.text(activity, "", 13f, Ui.MUTED, false)

        val info = Ui.column(activity)
        info.setPadding(
            Space.lg(activity), Space.sm(activity),
            Space.lg(activity), Space.xs(activity)
        )
        info.addView(turnLabel)
        info.addView(statusLabel, Ui.lpFullWidth(activity, 4f))

        val boardHolder = FrameLayout(activity)
        boardHolder.setPadding(
            Space.sm(activity), Space.sm(activity),
            Space.sm(activity), Space.sm(activity)
        )
        boardHolder.addView(
            board,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val footer = Ui.row(activity)
        footer.setPadding(
            Space.lg(activity), Space.sm(activity),
            Space.lg(activity), Space.lg(activity)
        )
        val diceSize = Ui.dp(activity, 72f)
        footer.addView(dice, LinearLayout.LayoutParams(diceSize, diceSize))

        val hint = Ui.text(activity, "برای ریختن تاس، روی تاس بزن", 12f, Ui.MUTED, false)
        hint.gravity = Gravity.CENTER
        footer.addView(hint, Ui.lpRowWeight(1f))

        root.addView(top, Ui.lpWrap())
        root.addView(info, Ui.lpWrap())
        root.addView(boardHolder, Ui.lpColumnWeight(1f))
        root.addView(footer, Ui.lpWrap())

        view = root
    }

    fun showTurn(player: Int, bot: Boolean) {
        turnLabel.text = "● نوبت: " + Players.name(player) + if (bot) " (کامپیوتر)" else ""
        turnLabel.setTextColor(Players.color(player))
    }

    fun setStatus(text: String) {
        statusLabel.text = text
    }

    fun showWin(player: Int) {
        FeedbackManager.play(activity, GameEvent.WIN)

        Dialogs.message(
            activity,
            "پایان بازی",
            Players.name(player) + " برنده شد! 🎉",
            "بازی دوباره",
            onRestart,
            "منو",
            onMenu
        )
    }
}
