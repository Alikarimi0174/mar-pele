package com.buffy.boardgames.engine

/**
 * What happens in Snakes and Ladders when a roll would pass square 100.
 *
 * The mode belongs to the rules, so the engine receives it from the settings
 * screen and stays free of Android code.
 */
enum class OvershootMode {

    /** The token stays on its square. */
    STAY,

    /** The token cannot move when the roll passes 100. */
    EXACT,

    /** The token bounces back: 100 - (from + value - 100). */
    BOUNCE;

    companion object {

        val DEFAULT: OvershootMode = STAY

        /** Reads a stored mode name, falling back to [DEFAULT]. */
        fun fromName(name: String?): OvershootMode =
            values().firstOrNull { it.name == name } ?: DEFAULT
    }
}
