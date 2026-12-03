package com.buffy.boardgames.ludo

/**
 * Geometry and constants of the standard 15x15 Ludo board.
 *
 * The 52 track cells are stored clockwise: player 0 starts at cell 1,6, player 1 at
 * 8,1, player 2 at 13,8 and player 3 at 6,13, so each start is 13 cells after the
 * previous one.
 *
 * Progress values:
 *   0       -> still in the yard
 *   1..51   -> on the main track (1 is the player's start square)
 *   52..56  -> in the player's home column
 *   57      -> home, in the centre triangle
 */
object LudoBoard {

    const val GRID = 15
    const val TOKENS = 4
    const val TRACK_SIZE = 52
    const val LAST_TRACK = 51
    const val HOME_PROGRESS = 57

    /** Stable color names for the rule markers, in player order. */
    val COLOR_NAMES = arrayOf("RED", "GREEN", "YELLOW", "BLUE")

    data class Cell(val c: Int, val r: Int)

    /** A point in grid units, measured from the top-left corner of the board. */
    data class Pos(val x: Float, val y: Float)

    val START = intArrayOf(0, 13, 26, 39)

    /** Start squares plus the four star squares: tokens here cannot be captured. */
    val SAFE = intArrayOf(0, 8, 13, 21, 26, 34, 39, 47)

    val TRACK: List<Cell> = listOf(
        // left arm, top row, moving right
        Cell(1, 6), Cell(2, 6), Cell(3, 6), Cell(4, 6), Cell(5, 6),
        // up the left side of the top arm
        Cell(6, 5), Cell(6, 4), Cell(6, 3), Cell(6, 2), Cell(6, 1), Cell(6, 0),
        // top middle cell
        Cell(7, 0),
        // down the right side of the top arm
        Cell(8, 0), Cell(8, 1), Cell(8, 2), Cell(8, 3), Cell(8, 4), Cell(8, 5),
        // right arm, top row, moving right
        Cell(9, 6), Cell(10, 6), Cell(11, 6), Cell(12, 6), Cell(13, 6), Cell(14, 6),
        // right middle cell
        Cell(14, 7),
        // right arm, bottom row, moving left
        Cell(14, 8), Cell(13, 8), Cell(12, 8), Cell(11, 8), Cell(10, 8), Cell(9, 8),
        // down the right side of the bottom arm
        Cell(8, 9), Cell(8, 10), Cell(8, 11), Cell(8, 12), Cell(8, 13), Cell(8, 14),
        // bottom middle cell
        Cell(7, 14),
        // up the left side of the bottom arm
        Cell(6, 14), Cell(6, 13), Cell(6, 12), Cell(6, 11), Cell(6, 10), Cell(6, 9),
        // left arm, bottom row, moving left
        Cell(5, 8), Cell(4, 8), Cell(3, 8), Cell(2, 8), Cell(1, 8), Cell(0, 8),
        // left middle cell, then the last cell before player 0's start square
        Cell(0, 7), Cell(0, 6)
    ).also {
        require(it.size == TRACK_SIZE) { "The track must have 52 cells" }
    }

    fun startOwner(cellIndex: Int): Int = START.indexOf(cellIndex)

    fun isSafe(cellIndex: Int): Boolean = SAFE.contains(cellIndex)

    /** Global track cell index for a player's progress value. */
    fun trackIndex(player: Int, progress: Int): Int =
        (START[player] + progress - 1) % TRACK_SIZE

    /** Top-left grid cell of a player's 6x6 yard. */
    fun yardOrigin(player: Int): Pos = when (player) {
        1 -> Pos(9f, 0f)
        2 -> Pos(9f, 9f)
        3 -> Pos(0f, 9f)
        else -> Pos(0f, 0f)
    }

    /** A cell of a player's home column; step runs from 1 to 5. */
    fun homeCell(player: Int, step: Int): Cell = when (player) {
        0 -> Cell(step, 7)
        1 -> Cell(7, step)
        2 -> Cell(14 - step, 7)
        else -> Cell(7, 14 - step)
    }

    /** Centre of a token's yard slot, in grid units. */
    private fun yardSlot(player: Int, token: Int): Pos {
        val origin = yardOrigin(player)
        val dx = if (token % 2 == 0) 1.6f else 3.6f
        val dy = if (token < 2) 1.6f else 3.6f
        return Pos(origin.x + dx, origin.y + dy)
    }

    private fun centre(cell: Cell): Pos = Pos(cell.c + 0.5f, cell.r + 0.5f)

    /** Visual centre of a token for a progress value, in grid units. */
    fun tokenPos(player: Int, token: Int, progress: Int): Pos = when {
        progress <= 0 -> yardSlot(player, token)
        progress <= LAST_TRACK -> centre(TRACK[trackIndex(player, progress)])
        progress < HOME_PROGRESS -> centre(homeCell(player, progress - 51))
        else -> when (player) {
            0 -> Pos(6.62f, 7.5f)
            1 -> Pos(7.5f, 6.62f)
            2 -> Pos(8.38f, 7.5f)
            else -> Pos(7.5f, 8.38f)
        }
    }

    /**
     * Points a token passes through when moving from [from] to [to], starting at its
     * current spot so the walk animation looks continuous.
     */
    fun pathPoints(player: Int, token: Int, from: Int, to: Int): List<Pos> {
        val points = ArrayList<Pos>()
        points.add(tokenPos(player, token, from))
        if (from <= 0) {
            points.add(tokenPos(player, token, 1))
            return points
        }
        var progress = from + 1
        while (progress <= to) {
            points.add(tokenPos(player, token, progress))
            progress++
        }
        return points
    }
}
