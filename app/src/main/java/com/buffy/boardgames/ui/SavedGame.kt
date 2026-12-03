package com.buffy.boardgames.ui

import android.content.Context
import com.buffy.boardgames.engine.EngineState
import com.buffy.boardgames.engine.OvershootMode

/**
 * A game that was in progress when the process died: which game it was, who
 * played which seat, the rule mode and the stable state to resume from.
 */
class SavedGame(
    val kind: GameKind,
    val bots: BooleanArray,
    val overshoot: OvershootMode,
    val phase: TurnPhase,
    val state: EngineState
) {

    /**
     * What "ادامه بازی" continues, in one line: the game, the seats, who
     * plays them and whose turn it is, e.g.
     * "منچ — ۲ نفره — من + کامپیوتر — نوبت قرمز".
     */
    fun summary(): String {
        val game = when (kind) {
            GameKind.LUDO -> "منچ"
            GameKind.SNAKES -> "مار و پله"
        }
        val seats = Ui.fa(bots.size) + " نفره"
        val botsPlaying = bots.count { it }
        val players = when {
            botsPlaying == 0 -> "همه انسان"
            !bots[0] && botsPlaying == bots.size - 1 -> "من + کامپیوتر"
            else -> Ui.fa(botsPlaying) + " کامپیوتر"
        }
        return "$game — $seats — $players — نوبت ${Players.name(state.current)}"
    }
}

/** What [SavedGames.load] found in storage. */
sealed class LoadResult {

    /** A save this app version can resume. */
    class Restored(val game: SavedGame) : LoadResult()

    /** No game is saved. */
    object None : LoadResult()

    /** A save from another app version; it was cleared and cannot resume. */
    object Incompatible : LoadResult()
}

/** Stores one in-progress game in SharedPreferences so it survives process death. */
object SavedGames {

    private const val FILE = "boardgames_saved"
    private const val KEY_KIND = "kind"
    private const val KEY_BOTS = "bots"
    private const val KEY_OVERSHOOT = "overshoot"
    private const val KEY_PHASE = "phase"
    private const val KEY_STATE = "state"

    fun save(
        context: Context,
        kind: GameKind,
        bots: BooleanArray,
        overshoot: OvershootMode,
        phase: TurnPhase,
        state: EngineState
    ) {
        val seats = StringBuilder(bots.size)
        for (bot in bots) seats.append(if (bot) '1' else '0')

        prefs(context).edit()
            .putString(KEY_KIND, kind.name)
            .putString(KEY_BOTS, seats.toString())
            .putString(KEY_OVERSHOOT, overshoot.name)
            .putString(KEY_PHASE, phase.name)
            .putString(KEY_STATE, state.encode())
            .commit()
    }

    /**
     * The saved game, or why there is none. A save this version cannot read
     * (for example one written before an update that changed the saved state) is
     * cleared here, so the menu can tell the player instead of silently
     * offering no way to continue.
     */
    fun load(context: Context): LoadResult {
        val prefs = prefs(context)
        val kind = prefs.getString(KEY_KIND, null)
        val seats = prefs.getString(KEY_BOTS, null)
        val overshoot = prefs.getString(KEY_OVERSHOOT, null)
        val phase = prefs.getString(KEY_PHASE, null)
        val state = prefs.getString(KEY_STATE, null)

        if (kind == null || seats == null || overshoot == null ||
            phase == null || state == null
        ) {
            return LoadResult.None
        }
        if (seats.length !in 2..4) return discard(context)

        val game = runCatching {
            SavedGame(
                GameKind.valueOf(kind),
                BooleanArray(seats.length) { seats[it] == '1' },
                OvershootMode.valueOf(overshoot),
                TurnPhase.valueOf(phase),
                EngineState.decode(state)
            )
        }.getOrNull()

        return if (game == null) discard(context) else LoadResult.Restored(game)
    }

    /** Removes a save this app version cannot read, so it stops being offered. */
    private fun discard(context: Context): LoadResult {
        clear(context)
        return LoadResult.Incompatible
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().commit()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
