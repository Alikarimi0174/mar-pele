package com.buffy.boardgames.ui

/**
 * Seat colors and Persian names shared by both games.
 */
object Players {

    val NAMES = arrayOf("قرمز", "سبز", "زرد", "آبی")

    val COLORS: IntArray
        get() = Palette.playerColors

    fun name(index: Int): String = NAMES[index % NAMES.size]

    fun color(index: Int): Int = COLORS[index % COLORS.size]
}
