package com.buffy.boardgames.ui

import com.buffy.boardgames.engine.EngineState
import com.buffy.boardgames.engine.OvershootMode
import org.junit.Assert.assertEquals
import org.junit.Test

/** JVM tests for the line the resume button shows. */
class SavedGameTest {

    private fun saved(
        kind: GameKind,
        bots: BooleanArray,
        current: Int
    ): SavedGame = SavedGame(
        kind,
        bots,
        OvershootMode.STAY,
        TurnPhase.ROLL,
        EngineState(bots.size, 1, current, 0, -1, List(bots.size) { IntArray(1) })
    )

    @Test
    fun meAndTheComputerSeatTheTurn() {
        val game = saved(GameKind.LUDO, booleanArrayOf(false, true, true), current = 1)

        assertEquals("منچ — ۳ نفره — من + کامپیوتر — نوبت سبز", game.summary())
    }

    @Test
    fun allHumansAreNamed() {
        val game = saved(GameKind.SNAKES, booleanArrayOf(false, false), current = 1)

        assertEquals("مار و پله — ۲ نفره — همه انسان — نوبت سبز", game.summary())
    }

    @Test
    fun otherSeatingsSayHowManyComputersPlay() {
        val game = saved(GameKind.LUDO, booleanArrayOf(true, false, true), current = 0)

        assertEquals("منچ — ۳ نفره — ۲ کامپیوتر — نوبت قرمز", game.summary())
    }

    @Test
    fun everySeatIsNamedInPersian() {
        val names = ArrayList<String>()
        for (seat in 0..3) {
            val game = saved(GameKind.LUDO, BooleanArray(4), seat)
            names.add(game.summary().substringAfter("نوبت "))
        }

        assertEquals(listOf("قرمز", "سبز", "زرد", "آبی"), names)
    }
}
