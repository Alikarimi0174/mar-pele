package com.buffy.boardgames.ui

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

enum class GameKind { LUDO, SNAKES }

/**
 * Start screen: choose the game, how many people play and whether the other
 * seats are played by the computer.
 */
class MenuScreen(
    private val activity: Activity,
    private val onSettings: () -> Unit,
    private val onAbout: () -> Unit,
    private val onStart: (GameKind, Int, Boolean) -> Unit,
    private val onResume: (() -> Unit)? = null,
    private val notice: String? = null,
    private val resumeDetails: String? = null,
    private val onDeleteSaved: (() -> Unit)? = null
) {

    companion object {
        /** The message shown when an old save could not be resumed. */
        const val UNSUPPORTED_SAVE =
            "ذخیره‌ی بازی با این نسخه سازگار نبود و پاک شد؛ بازی جدید را شروع کن."
    }

    val view: ScrollView

    private var playerCount = 2
    private var withBots = true

    private val countChips = ArrayList<TextView>()
    private val modeChips = ArrayList<TextView>()

    init {
        val scroll = ScrollView(activity)
        scroll.setBackgroundColor(Ui.BG)
        scroll.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val column = Ui.column(activity)
        column.setPadding(
            Space.xl(activity), Space.xxxl(activity),
            Space.xl(activity), Space.xxxl(activity)
        )

        val title = Ui.text(activity, "منچ و مارپله", 26f, Ui.ACCENT, true)
        title.gravity = Gravity.CENTER
        column.addView(title, Ui.lpWrap())

        val subtitle = Ui.text(
            activity,
            "بازی نوبتی روی یک گوشی — ۲ تا ۴ نفر",
            13f,
            Ui.MUTED,
            false
        )
        subtitle.gravity = Gravity.CENTER
        column.addView(subtitle, Ui.lpFullWidth(activity, 8f))

        val warning = notice
        if (warning != null) {
            val card = Ui.column(activity)
            card.setPadding(
                Space.lg(activity), Space.md(activity),
                Space.lg(activity), Space.md(activity)
            )
            card.background = Ui.panel(activity)

            val body = Ui.text(activity, warning, 13f, Ui.ACCENT, false)
            body.setLineSpacing(Space.xs(activity).toFloat(), 1f)
            card.addView(body, Ui.lpFullWidth(activity, 0f))

            column.addView(card, Ui.lpFullWidth(activity, 14f))
        }

        val resumeAction = onResume
        if (resumeAction != null) {
            val details = resumeDetails
            val label = if (details == null) "ادامه بازی" else "ادامه بازی\n" + details
            column.addView(
                Ui.button(activity, label, true, resumeAction),
                Ui.lpFullWidth(activity, 14f)
            )
        }

        val deleteAction = onDeleteSaved
        if (resumeAction != null && deleteAction != null) {
            column.addView(
                Ui.ghostButton(activity, "حذف بازی ذخیرهشده", deleteAction),
                Ui.lpFullWidth(activity, 8f)
            )
        }

        column.addView(
            Ui.text(activity, "تعداد بازیکن", 13f, Ui.MUTED, true),
            Ui.lpFullWidth(activity, 26f)
        )

        val countRow = Ui.row(activity)
        countRow.gravity = Gravity.CENTER
        for (count in 2..4) {
            val chip = chip(Ui.fa(count) + " نفره")
            chip.setOnClickListener {
                playerCount = count
                refreshChips()
            }
            countRow.addView(chip, Ui.lpChip(activity))
            countChips.add(chip)
        }
        column.addView(countRow, Ui.lpMatchWidth())

        column.addView(
            Ui.text(activity, "حریف", 13f, Ui.MUTED, true),
            Ui.lpFullWidth(activity, 14f)
        )

        val modeRow = Ui.row(activity)
        modeRow.gravity = Gravity.CENTER
        val modes = arrayOf("من + کامپیوتر", "همه انسان")
        for (index in modes.indices) {
            val chip = chip(modes[index])
            chip.setOnClickListener {
                withBots = index == 0
                refreshChips()
            }
            modeRow.addView(chip, Ui.lpChip(activity))
            modeChips.add(chip)
        }
        column.addView(modeRow, Ui.lpMatchWidth())

        column.addView(
            card(
                GameKind.LUDO,
                "منچ",
                "چهار مهره، تاس شش، زدن مهره‌ی حریف، راه خانه و رسیدن به مرکز"
            ),
            Ui.lpFullWidth(activity, 24f)
        )

        column.addView(
            card(
                GameKind.SNAKES,
                "مار و پله",
                "۱۰۰ خانه؛ پله بالا می‌برد، مار پایین می‌آورد و باید دقیقاً به ۱۰۰ برسی"
            ),
            Ui.lpFullWidth(activity, 14f)
        )

        column.addView(
            Ui.button(activity, "قوانین بازی‌ها", false) {
                Dialogs.rules(
                    activity,
                    "قوانین بازی‌ها",
                    RulesText.ludo + "\n\n" + RulesText.snakes
                )
            },
            Ui.lpFullWidth(activity, 24f)
        )

        column.addView(
            Ui.button(activity, "تنظیمات", false, onSettings),
            Ui.lpFullWidth(activity, 12f)
        )

        column.addView(
            Ui.button(activity, "درباره سازنده", false, onAbout),
            Ui.lpFullWidth(activity, 10f)
        )

        scroll.addView(column)
        view = scroll
        refreshChips()
    }

    private fun card(kind: GameKind, name: String, description: String): LinearLayout {
        val card = Ui.column(activity)
        card.setPadding(
            Space.lg(activity), Space.lg(activity),
            Space.lg(activity), Space.lg(activity)
        )
        card.background = Ui.panel(activity)
        card.isClickable = true

        card.addView(Ui.text(activity, name, 20f, Ui.ACCENT, true))

        val body = Ui.text(activity, description, 13f, Ui.MUTED, false)
        body.setLineSpacing(Space.xs(activity).toFloat(), 1f)
        card.addView(body, Ui.lpFullWidth(activity, 8f))

        card.addView(
            Ui.text(activity, "شروع بازی ▸", 13f, Ui.TEXT, true),
            Ui.lpFullWidth(activity, 14f)
        )

        card.setOnClickListener {
            if (onResume == null) {
                onStart(kind, playerCount, withBots)
            } else {
                // A new game clears the save, so ask before losing it.
                Dialogs.message(
                    activity,
                    "شروع بازی جدید؟",
                    "بازی ذخیرهشده پاک می‌شود و از اول شروع می‌کنی.",
                    "شروع بازی جدید",
                    { onStart(kind, playerCount, withBots) },
                    "انصراف",
                    {},
                    dismissible = true
                )
            }
        }
        return card
    }

    private fun chip(label: String): TextView = Ui.chip(activity, label, false)

    private fun refreshChips() {
        Ui.styleChips(countChips, playerCount - 2)
        Ui.styleChips(modeChips, if (withBots) 0 else 1)
    }
}
