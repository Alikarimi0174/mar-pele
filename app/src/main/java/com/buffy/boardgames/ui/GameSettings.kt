package com.buffy.boardgames.ui

import android.content.Context
import com.buffy.boardgames.engine.OvershootMode

/**
 * The persisted settings for both games: the over-100 rule mode and whether
 * sound and haptics are on. The rule engines stay pure, so the screens pass
 * the mode into the engine when a game starts.
 */
object GameSettings {

    private const val FILE = "boardgames_settings"
    private const val KEY_OVERSHOOT = "overshoot_mode"
    private const val KEY_SOUND = "sound"
    private const val KEY_HAPTICS = "haptics"

    fun overshootMode(context: Context): OvershootMode =
        OvershootMode.fromName(prefs(context).getString(KEY_OVERSHOOT, null))

    fun setOvershootMode(context: Context, mode: OvershootMode) {
        prefs(context).edit().putString(KEY_OVERSHOOT, mode.name).apply()
    }

    fun sound(context: Context): Boolean = prefs(context).getBoolean(KEY_SOUND, true)

    fun setSound(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SOUND, enabled).apply()
    }

    fun haptics(context: Context): Boolean = prefs(context).getBoolean(KEY_HAPTICS, true)

    fun setHaptics(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_HAPTICS, enabled).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
