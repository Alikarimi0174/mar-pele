package com.buffy.boardgames.ui

import android.content.Context
import com.buffy.boardgames.R

/**
 * The semantic colors, read from `res/values/colors.xml`.
 *
 * That file is the only place that defines a color. MainActivity loads this
 * palette before it builds any view, so no view ever draws an unloaded value.
 */
object Palette {

    var background: Int = 0
        private set
    var panel: Int = 0
        private set
    var panel2: Int = 0
        private set
    var border: Int = 0
        private set

    var text: Int = 0
        private set
    var muted: Int = 0
        private set

    var accent: Int = 0
        private set
    var onAccent: Int = 0
        private set

    var trackCell: Int = 0
        private set
    var safeDot: Int = 0
        private set
    var tokenLine: Int = 0
        private set

    var boardPaper: Int = 0
        private set
    var boardPaperEdge: Int = 0
        private set
    var boardCellLight: Int = 0
        private set
    var boardCellDark: Int = 0
        private set
    var boardStrip: Int = 0
        private set
    var boardLabel: Int = 0
        private set
    var boardNumber: Int = 0
        private set
    var ladder: Int = 0
        private set
    var snakeGreen: Int = 0
        private set
    var snakeRed: Int = 0
        private set

    var diceFace: Int = 0
        private set
    var diceEdge: Int = 0
        private set
    var dicePip: Int = 0
        private set

    var playerColors: IntArray = IntArray(4)
        private set

    /** Reads every semantic color; call it before the first view is built. */
    fun load(context: Context) {
        background = color(context, R.color.ink)
        panel = color(context, R.color.panel)
        panel2 = color(context, R.color.panel2)
        border = color(context, R.color.border)

        text = color(context, R.color.text)
        muted = color(context, R.color.muted)

        accent = color(context, R.color.accent)
        onAccent = color(context, R.color.on_accent)

        trackCell = color(context, R.color.track_cell)
        safeDot = color(context, R.color.safe_dot)
        tokenLine = color(context, R.color.token_line)

        boardPaper = color(context, R.color.board_paper)
        boardPaperEdge = color(context, R.color.board_paper_edge)
        boardCellLight = color(context, R.color.board_cell_light)
        boardCellDark = color(context, R.color.board_cell_dark)
        boardStrip = color(context, R.color.board_strip)
        boardLabel = color(context, R.color.board_label)
        boardNumber = color(context, R.color.board_number)
        ladder = color(context, R.color.ladder)
        snakeGreen = color(context, R.color.snake_green)
        snakeRed = color(context, R.color.snake_red)

        diceFace = color(context, R.color.dice_face)
        diceEdge = color(context, R.color.dice_edge)
        dicePip = color(context, R.color.dice_pip)

        playerColors = intArrayOf(
            color(context, R.color.player_red),
            color(context, R.color.player_green),
            color(context, R.color.player_yellow),
            color(context, R.color.player_blue)
        )
    }

    @Suppress("DEPRECATION")
    private fun color(context: Context, id: Int): Int = context.resources.getColor(id)
}
