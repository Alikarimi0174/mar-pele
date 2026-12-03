package com.buffy.boardgames.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for the pure turn loop, with fake dice and a fake scheduler. */
class TurnControllerTest {

    private class FakeDice : TurnDice {
        var spins = 0
            private set
        private var callback: ((Int) -> Unit)? = null

        override fun spin(onValue: (Int) -> Unit) {
            spins++
            callback = onValue
        }

        fun roll(value: Int) {
            callback!!.invoke(value)
        }
    }

    private class FakeScheduler : TurnScheduler {
        private val tasks = ArrayList<Pair<Long, () -> Unit>>()

        override fun schedule(delayMs: Long, action: () -> Unit) {
            tasks.add(delayMs to action)
        }

        fun delays(): List<Long> = tasks.map { it.first }

        fun runLast() {
            tasks.removeAt(tasks.size - 1).second()
        }
    }

    private class Hooks {
        val events = ArrayList<String>()
    }

    private fun turn(
        bots: BooleanArray = BooleanArray(3),
        dice: FakeDice = FakeDice(),
        scheduler: FakeScheduler = FakeScheduler(),
        seat: () -> Int = { 0 },
        endTurn: () -> Unit = {},
        hooks: Hooks = Hooks(),
        onRoll: (Int) -> Unit = {}
    ): TurnController = TurnController(
        bots,
        dice,
        scheduler,
        seat,
        endTurn,
        onRoll = onRoll,
        onTurn = { player, bot -> hooks.events.add("turn $player bot=$bot") },
        onStatus = { text -> hooks.events.add("status $text") },
        onFeedback = { feedback -> hooks.events.add("feedback $feedback") }
    )

    @Test
    fun initShowsTheFirstTurn() {
        val scheduler = FakeScheduler()
        val hooks = Hooks()

        val controller = turn(scheduler = scheduler, hooks = hooks)

        assertEquals(listOf("turn 0 bot=false", "status تاس را بزن"), hooks.events)
        assertEquals(TurnPhase.ROLL, controller.phase)
        assertTrue(scheduler.delays().isEmpty())
    }

    @Test
    fun aRollSpinsOnceAndReportsTheValue() {
        val dice = FakeDice()
        val hooks = Hooks()
        var rolled = -1
        val controller = turn(dice = dice, hooks = hooks) { rolled = it }

        controller.tryRoll()

        assertEquals(TurnPhase.BUSY, controller.phase)
        assertEquals(1, dice.spins)
        assertEquals(
            listOf("status تاس در حال ریختن…", "feedback ROLL"),
            hooks.events.drop(2)
        )

        dice.roll(4)
        assertEquals(4, rolled)
    }

    @Test
    fun aSecondRollWhileBusyIsRejected() {
        val dice = FakeDice()
        val hooks = Hooks()
        val controller = turn(dice = dice, hooks = hooks)

        controller.tryRoll()
        controller.tryRoll()

        assertEquals(1, dice.spins)
        assertEquals("feedback INVALID", hooks.events.last())
    }

    @Test
    fun passTurnReportsWhenTheNextTurnIsReady() {
        val scheduler = FakeScheduler()
        var ready = 0
        val controller = turn(scheduler = scheduler)

        controller.passTurn(600L) { ready++ }

        assertEquals(0, ready)

        scheduler.runLast()

        assertEquals(1, ready)
        assertEquals(TurnPhase.ROLL, controller.phase)
    }

    @Test
    fun passTurnWaitsThenHandsTheTurnOver() {
        val scheduler = FakeScheduler()
        val hooks = Hooks()
        var seat = 0
        var ended = 0
        val controller = turn(
            scheduler = scheduler,
            seat = { seat },
            endTurn = {
                ended++
                seat++
            },
            hooks = hooks
        )

        controller.passTurn(600L)

        assertEquals(TurnPhase.BUSY, controller.phase)
        assertEquals(0, ended)
        assertEquals(listOf(600L), scheduler.delays())

        scheduler.runLast()

        assertEquals(1, ended)
        assertEquals(TurnPhase.ROLL, controller.phase)
        assertEquals(
            listOf("turn 1 bot=false", "status تاس را بزن"),
            hooks.events.takeLast(2)
        )
    }

    @Test
    fun keepTurnKeepsTheSamePlayer() {
        val scheduler = FakeScheduler()
        val hooks = Hooks()
        val controller = turn(scheduler = scheduler, hooks = hooks)

        controller.keepTurn()

        assertEquals(TurnPhase.ROLL, controller.phase)
        assertEquals("turn 0 bot=false", hooks.events.last())
        assertTrue(scheduler.delays().isEmpty())
    }

    @Test
    fun aBotRollsOnItsOwnTurn() {
        val dice = FakeDice()
        val scheduler = FakeScheduler()
        val controller = turn(
            bots = booleanArrayOf(true, false, false),
            dice = dice,
            scheduler = scheduler
        )

        assertEquals(listOf(800L), scheduler.delays())

        scheduler.runLast()

        assertEquals(1, dice.spins)
        assertEquals(TurnPhase.BUSY, controller.phase)
    }

    @Test
    fun theTurnMovesToTheNextBot() {
        val dice = FakeDice()
        val scheduler = FakeScheduler()
        var seat = 0
        val controller = turn(
            bots = booleanArrayOf(false, true, false),
            dice = dice,
            scheduler = scheduler,
            seat = { seat },
            endTurn = { seat++ }
        )

        controller.passTurn(650L)
        scheduler.runLast()

        assertEquals(listOf(800L), scheduler.delays())
        assertEquals(0, dice.spins)

        scheduler.runLast()

        assertEquals(1, dice.spins)
        assertEquals(TurnPhase.BUSY, controller.phase)
    }

    @Test
    fun aRollStartRunsBeforeTheStatus() {
        val hooks = Hooks()
        val controller = TurnController(
            BooleanArray(3),
            FakeDice(),
            FakeScheduler(),
            { 0 },
            {},
            onRoll = {},
            onRollStart = { hooks.events.add("clear") },
            onTurn = { player, bot -> hooks.events.add("turn $player bot=$bot") },
            onStatus = { text -> hooks.events.add("status $text") }
        )

        controller.tryRoll()

        assertEquals(listOf("turn 0 bot=false", "status تاس را بزن", "clear", "status تاس در حال ریختن…"), hooks.events)
    }
}
