package com.buffy.boardgames.ui

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.ScrollView

/**
 * About the developer. It shows only the details that exist in the project and
 * never invents a name, email or website.
 */
class AboutScreen(
    private val activity: Activity,
    private val onBack: () -> Unit
) {

    val view: ScrollView

    init {
        val scroll = ScrollView(activity)
        scroll.setBackgroundColor(Ui.BG)
        scroll.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val column = Ui.column(activity)
        column.setPadding(
            Space.xl(activity), Space.xxxl(activity),
            Space.xl(activity), Space.xxxl(activity)
        )

        val title = Ui.text(activity, "درباره سازنده", 26f, Ui.ACCENT, true)
        title.gravity = Gravity.CENTER
        column.addView(title, Ui.lpWrap())

        val card = Ui.column(activity)
        card.setPadding(
            Space.lg(activity), Space.lg(activity),
            Space.lg(activity), Space.lg(activity)
        )
        card.background = Ui.panel(activity)

        card.addView(Ui.text(activity, "سازنده: بافی", 15f, Ui.TEXT, true))
        card.addView(
            Ui.text(activity, "بسته: com.buffy.boardgames", 14f, Ui.MUTED, false),
            Ui.lpFullWidth(activity, 8f)
        )
        card.addView(
            Ui.text(activity, "نسخه: " + version(), 14f, Ui.MUTED, false),
            Ui.lpFullWidth(activity, 6f)
        )

        val body = Ui.text(
            activity,
            "دو بازی منچ و مار و پله که فقط با ویوها و Canvas خود اندروید ساخته " +
                "شده‌اند؛ قوانین بازی‌ها از ظاهر جدا هستند و همه‌ی متن‌ها فارسی و راست‌به‌چپ‌اند.",
            13f,
            Ui.MUTED,
            false
        )
        body.setLineSpacing(Space.xs(activity).toFloat(), 1f)
        card.addView(body, Ui.lpFullWidth(activity, 14f))

        column.addView(card, Ui.lpFullWidth(activity, 22f))
        column.addView(
            Ui.button(activity, "بازگشت", true, onBack),
            Ui.lpFullWidth(activity, 24f)
        )

        scroll.addView(column)
        view = scroll
    }

    /** Reads the version already configured for the app, e.g. "1.0". */
    @Suppress("DEPRECATION")
    private fun version(): String = try {
        activity.packageManager.getPackageInfo(activity.packageName, 0).versionName ?: "—"
    } catch (error: Exception) {
        "—"
    }
}
