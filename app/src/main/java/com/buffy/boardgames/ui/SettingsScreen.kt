package com.buffy.boardgames.ui

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.buffy.boardgames.engine.OvershootMode

/**
 * Persian settings: the over-100 rule mode of Snakes and Ladders, sound and
 * haptics. Every choice is saved at once, so a new game uses it.
 */
class SettingsScreen(
    private val activity: Activity,
    private val onBack: () -> Unit,
    private val onAbout: () -> Unit
) {

    val view: ScrollView

    private val modeChips = ArrayList<TextView>()
    private val soundChips = ArrayList<TextView>()
    private val hapticChips = ArrayList<TextView>()

    private var mode = GameSettings.overshootMode(activity)
    private var sound = GameSettings.sound(activity)
    private var haptics = GameSettings.haptics(activity)

    init {
        val scroll = ScrollView(activity)
        scroll.setBackgroundColor(Ui.BG)
        scroll.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val column = Ui.column(activity)
        column.setPadding(
            Space.xl(activity), Space.xxxl(activity),
            Space.xl(activity), Space.xxxl(activity)
        )

        val title = Ui.text(activity, "تنظیمات", 26f, Ui.ACCENT, true)
        title.gravity = Gravity.CENTER
        column.addView(title, Ui.lpWrap())

        column.addView(
            Ui.text(activity, "حالت بیش از ۱۰۰", 14f, Ui.TEXT, true),
            Ui.lpFullWidth(activity, 26f)
        )
        column.addView(
            Ui.text(
                activity,
                "اگر عدد تاس در مار و پله از ۱۰۰ بیشتر شود، این حالت تعیین می‌کند چه بشود.",
                13f,
                Ui.MUTED,
                false
            ),
            Ui.lpFullWidth(activity, 6f)
        )

        val modes = arrayOf(
            OvershootMode.STAY to "ماندن در جا",
            OvershootMode.EXACT to "دقیق",
            OvershootMode.BOUNCE to "برگشت به عقب"
        )
        val modeRow = Ui.row(activity)
        modeRow.gravity = Gravity.CENTER
        for (entry in modes) {
            val chip = Ui.chip(activity, entry.second, false)
            chip.setOnClickListener {
                mode = entry.first
                GameSettings.setOvershootMode(activity, entry.first)
                refresh()
            }
            modeRow.addView(chip, Ui.lpChip(activity))
            modeChips.add(chip)
        }
        column.addView(modeRow, Ui.lpMatchWidth())

        column.addView(
            Ui.text(activity, "صدا", 14f, Ui.TEXT, true),
            Ui.lpFullWidth(activity, 22f)
        )
        addToggleRow(column, soundChips) { enabled ->
            sound = enabled
            GameSettings.setSound(activity, enabled)
            if (enabled) FeedbackManager.play(activity, GameEvent.MOVE)
            refresh()
        }

        column.addView(
            Ui.text(activity, "لرزش", 14f, Ui.TEXT, true),
            Ui.lpFullWidth(activity, 18f)
        )
        addToggleRow(column, hapticChips) { enabled ->
            haptics = enabled
            GameSettings.setHaptics(activity, enabled)
            refresh()
        }

        column.addView(
            Ui.text(activity, "زبان", 14f, Ui.TEXT, true),
            Ui.lpFullWidth(activity, 18f)
        )
        column.addView(
            Ui.text(activity, "فارسی — راست‌به‌چپ", 13f, Ui.MUTED, false),
            Ui.lpFullWidth(activity, 6f)
        )

        column.addView(
            Ui.button(activity, "درباره سازنده", false, onAbout),
            Ui.lpFullWidth(activity, 26f)
        )
        column.addView(
            Ui.button(activity, "بازگشت", true, onBack),
            Ui.lpFullWidth(activity, 12f)
        )

        scroll.addView(column)
        view = scroll
        refresh()
    }

    private fun addToggleRow(
        column: LinearLayout,
        chips: ArrayList<TextView>,
        onPick: (Boolean) -> Unit
    ) {
        val row = Ui.row(activity)
        row.gravity = Gravity.CENTER
        for (enabled in booleanArrayOf(true, false)) {
            val chip = Ui.chip(activity, if (enabled) "فعال" else "غیرفعال", false)
            chip.setOnClickListener { onPick(enabled) }
            row.addView(chip, Ui.lpChip(activity))
            chips.add(chip)
        }
        column.addView(row, Ui.lpMatchWidth())
    }

    private fun refresh() {
        Ui.styleChips(modeChips, mode.ordinal)
        Ui.styleChips(soundChips, if (sound) 0 else 1)
        Ui.styleChips(hapticChips, if (haptics) 0 else 1)
    }
}
