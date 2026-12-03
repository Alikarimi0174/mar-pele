package com.buffy.boardgames.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.buffy.boardgames.R
import kotlin.math.roundToInt

/**
 * The shared visual tokens: colors from [Palette], spacing from [Space] and the
 * reusable text, chip and layout helpers for the right-to-left UI.
 */
object Ui {

    val BG: Int get() = Palette.background
    val PANEL: Int get() = Palette.panel
    val PANEL2: Int get() = Palette.panel2
    val BORDER: Int get() = Palette.border
    val TEXT: Int get() = Palette.text
    val MUTED: Int get() = Palette.muted
    val ACCENT: Int get() = Palette.accent
    val ON_ACCENT: Int get() = Palette.onAccent

    val TRACK_CELL: Int get() = Palette.trackCell
    val SAFE_DOT: Int get() = Palette.safeDot
    val TOKEN_LINE: Int get() = Palette.tokenLine

    val BOARD_PAPER: Int get() = Palette.boardPaper
    val BOARD_PAPER_EDGE: Int get() = Palette.boardPaperEdge
    val BOARD_CELL_LIGHT: Int get() = Palette.boardCellLight
    val BOARD_CELL_DARK: Int get() = Palette.boardCellDark
    val BOARD_STRIP: Int get() = Palette.boardStrip
    val BOARD_LABEL: Int get() = Palette.boardLabel
    val BOARD_NUMBER: Int get() = Palette.boardNumber
    val LADDER: Int get() = Palette.ladder
    val SNAKE_GREEN: Int get() = Palette.snakeGreen
    val SNAKE_RED: Int get() = Palette.snakeRed

    val DICE_FACE: Int get() = Palette.diceFace
    val DICE_EDGE: Int get() = Palette.diceEdge
    val DICE_PIP: Int get() = Palette.dicePip

    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun dp(context: Context, value: Float): Int =
        (value * context.resources.displayMetrics.density).roundToInt()

    /** Converts a number to Persian digits, e.g. 57 -> "۵۷". */
    fun fa(value: Int): String {
        val text = value.toString()
        val builder = StringBuilder(text.length)
        for (ch in text) builder.append(PERSIAN_DIGITS[ch - '0'])
        return builder.toString()
    }

    fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    /** The reusable panel and dialog background from res/drawable/bg_dialog.xml. */
    fun panel(context: Context): Drawable? = context.getDrawable(R.drawable.bg_dialog)

    fun text(context: Context, value: String, sizeSp: Float, color: Int, bold: Boolean = false): TextView {
        val view = TextView(context)
        view.text = value
        view.setTextColor(color)
        view.textSize = sizeSp
        view.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        view.includeFontPadding = false
        view.textDirection = View.TEXT_DIRECTION_RTL
        return view
    }

    fun button(context: Context, label: String, primary: Boolean, onClick: () -> Unit): TextView {
        val view = text(context, label, 15f, if (primary) ON_ACCENT else TEXT, true)
        view.gravity = Gravity.CENTER
        view.setPadding(
            Space.xl(context), Space.md(context),
            Space.xl(context), Space.md(context)
        )
        view.background = context.getDrawable(
            if (primary) R.drawable.btn_primary else R.drawable.btn_secondary
        )
        view.setOnClickListener { onClick() }
        return view
    }

    fun ghostButton(context: Context, label: String, onClick: () -> Unit): TextView {
        val view = text(context, label, 13f, MUTED, true)
        view.gravity = Gravity.CENTER
        view.setPadding(
            Space.md(context), Space.sm(context),
            Space.md(context), Space.sm(context)
        )
        view.background = context.getDrawable(R.drawable.bg_panel)
        view.setOnClickListener { onClick() }
        return view
    }

    /** A choice chip for the menu and the settings screen. */
    fun chip(context: Context, label: String, selected: Boolean): TextView {
        val view = text(context, label, 13f, MUTED, true)
        view.gravity = Gravity.CENTER
        view.setPadding(
            Space.md(context), Space.sm(context),
            Space.md(context), Space.sm(context)
        )
        styleChip(view, selected)
        return view
    }

    /** Repaints a chip for its selected or unselected state. */
    fun styleChip(chip: TextView, selected: Boolean) {
        chip.setTextColor(if (selected) ON_ACCENT else MUTED)
        chip.background = chip.context.getDrawable(
            if (selected) R.drawable.chip_selected else R.drawable.chip_unselected
        )
    }

    /** A chip row's spacing, shared by the menu and the settings screen. */
    fun lpChip(context: Context): LinearLayout.LayoutParams {
        val params = lpWrap()
        params.setMargins(Space.xs(context), Space.sm(context), Space.xs(context), 0)
        return params
    }

    /** Paints a row of chips for the selected index. */
    fun styleChips(chips: List<TextView>, selectedIndex: Int) {
        for (index in chips.indices) {
            styleChip(chips[index], index == selectedIndex)
        }
    }

    fun column(context: Context): LinearLayout {
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        return layout
    }

    fun row(context: Context): LinearLayout {
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.HORIZONTAL
        layout.gravity = Gravity.CENTER_VERTICAL
        return layout
    }

    fun lpWrap(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

    fun lpRowWeight(weight: Float): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)

    fun lpMatchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

    fun lpColumnWeight(weight: Float): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, weight)

    /** Full width with an optional top margin; the one layout token the screens share. */
    fun lpFullWidth(context: Context, topDp: Float): LinearLayout.LayoutParams {
        val params = lpMatchWidth()
        params.setMargins(0, dp(context, topDp), 0, 0)
        return params
    }
}

/**
 * Spacing tokens from `res/values/dimens.xml`, so every screen shares one scale
 * instead of picking its own dp values.
 */
object Space {

    fun xs(context: Context): Int = size(context, R.dimen.space_xs)
    fun sm(context: Context): Int = size(context, R.dimen.space_sm)
    fun md(context: Context): Int = size(context, R.dimen.space_md)
    fun lg(context: Context): Int = size(context, R.dimen.space_lg)
    fun xl(context: Context): Int = size(context, R.dimen.space_xl)
    fun xxl(context: Context): Int = size(context, R.dimen.space_xxl)
    fun xxxl(context: Context): Int = size(context, R.dimen.space_xxxl)

    private fun size(context: Context, id: Int): Int =
        context.resources.getDimensionPixelSize(id)
}
