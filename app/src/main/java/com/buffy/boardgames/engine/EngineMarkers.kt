package com.buffy.boardgames.engine

/**
 * Machine-readable rule markers such as `OVERSHOOT_STAY from=97 value=5`.
 *
 * The engine is pure Kotlin, so it never calls Android's logger itself: the UI
 * installs a sink that writes every marker to logcat as `ENGINE: <marker>`, and
 * the tests install their own sink to read the markers directly.
 */
object EngineMarkers {

    private var sink: ((String) -> Unit)? = null

    /** Replaces the sink; pass null to stop collecting markers. */
    fun install(sink: ((String) -> Unit)?) {
        this.sink = sink
    }

    fun emit(marker: String) {
        sink?.invoke(marker)
    }
}
