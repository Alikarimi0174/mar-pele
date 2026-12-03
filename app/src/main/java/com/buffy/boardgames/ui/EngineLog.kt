package com.buffy.boardgames.ui

import android.util.Log
import com.buffy.boardgames.engine.EngineMarkers

/**
 * Writes the engine's rule markers to logcat as `ENGINE: <marker>`, so the
 * emulator tests can check the rules with `adb logcat -d | grep "ENGINE:"`.
 */
object EngineLog {

    private const val TAG = "BoardGames"

    fun install() {
        EngineMarkers.install { marker -> Log.i(TAG, "ENGINE: " + marker) }
    }

    fun uninstall() {
        EngineMarkers.install(null)
    }
}
