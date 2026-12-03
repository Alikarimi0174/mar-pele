package com.buffy.boardgames.snakes

/**
 * The 10x10 Snakes and Ladders board.
 *
 * Square 1 is the bottom-left corner and the numbering snakes upwards: row one
 * runs left to right, row two right to left, and so on up to square 100.
 *
 * Position 0 means "not on the board yet"; those tokens wait in the start strip
 * below the board.
 */
object SnakesBoard {

    const val SIZE = 10
    const val LAST = 100

    val LADDERS = mapOf(
        4 to 14,
        9 to 31,
        21 to 42,
        28 to 84,
        36 to 44,
        51 to 67,
        71 to 91,
        80 to 100
    )

    val SNAKES = mapOf(
        16 to 6,
        47 to 26,
        49 to 11,
        56 to 53,
        62 to 19,
        64 to 60,
        87 to 24,
        93 to 73,
        95 to 75,
        98 to 78
    )

    /** A point in grid units, measured from the top-left of the grid area. */
    data class Pos(val x: Float, val y: Float)

    fun jump(square: Int): Int = LADDERS[square] ?: SNAKES[square] ?: 0

    fun isLadder(square: Int): Boolean = LADDERS.containsKey(square)

    fun isSnake(square: Int): Boolean = SNAKES.containsKey(square)

    fun cellPos(square: Int): Pos {
        val index = square - 1
        val row = index / SIZE
        val column = if (row % 2 == 0) index % SIZE else SIZE - 1 - (index % SIZE)
        return Pos(column + 0.5f, SIZE - row - 0.5f)
    }

    private fun startPos(player: Int): Pos = Pos(1f + player * 2.2f, 10.48f)

    fun tokenPos(player: Int, square: Int): Pos =
        if (square <= 0) startPos(player) else cellPos(square)
}
