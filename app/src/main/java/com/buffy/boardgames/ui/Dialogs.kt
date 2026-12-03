package com.buffy.boardgames.ui

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Panel-style dialogs built from plain views so they match the game theme.
 */
object Dialogs {

    fun message(
        context: Context,
        title: String,
        body: String,
        primaryLabel: String,
        onPrimary: () -> Unit,
        secondaryLabel: String? = null,
        onSecondary: (() -> Unit)? = null,
        dismissible: Boolean = false
    ) {
        val content = Ui.column(context)
        content.setPadding(
            Space.xl(context), Space.xl(context),
            Space.xl(context), Space.lg(context)
        )

        val heading = Ui.text(context, title, 18f, Ui.ACCENT, true)
        heading.gravity = Gravity.CENTER
        content.addView(heading)

        val text = Ui.text(context, body, 14f, Ui.TEXT, false)
        text.gravity = Gravity.CENTER
        text.setPadding(0, Space.md(context), 0, Space.lg(context))
        content.addView(text)

        var dialog: Dialog? = null

        val primary = Ui.button(context, primaryLabel, true) {
            dialog?.dismiss()
            onPrimary()
        }
        content.addView(primary, Ui.lpFullWidth(context, 0f))

        if (secondaryLabel != null && onSecondary != null) {
            val secondary = Ui.button(context, secondaryLabel, false) {
                dialog?.dismiss()
                onSecondary()
            }
            content.addView(secondary, Ui.lpFullWidth(context, 10f))
        }

        // The win dialog is the only way back, so it must not be dismissed by a
        // stray tap outside it or the Back key. A confirmation may be.
        dialog = showPanel(context, content, dismissible = dismissible)
    }

    fun rules(context: Context, title: String, body: String) {
        val content = Ui.column(context)
        content.setPadding(
            Space.xl(context), Space.xl(context),
            Space.xl(context), Space.lg(context)
        )

        val heading = Ui.text(context, title, 18f, Ui.ACCENT, true)
        heading.gravity = Gravity.CENTER
        content.addView(heading)

        val text: TextView = Ui.text(context, body, 14f, Ui.TEXT, false)
        text.setLineSpacing(Space.sm(context).toFloat(), 1f)
        text.setPadding(0, Space.md(context), 0, Space.md(context))

        val scroll = ScrollView(context)
        scroll.addView(
            text,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        val maxHeight = (context.resources.displayMetrics.heightPixels * 0.6f).toInt()
        content.addView(
            scroll,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, maxHeight)
        )

        val dialog = showPanel(context, content)
        val close = Ui.button(context, "بستن", true) { dialog.dismiss() }
        content.addView(close, Ui.lpFullWidth(context, 0f))
    }

    private fun showPanel(
        context: Context,
        content: LinearLayout,
        dismissible: Boolean = true
    ): Dialog {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(content)

        val window = dialog.window
        if (window != null) {
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val width = (context.resources.displayMetrics.widthPixels * 0.9f).toInt()
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            window.setGravity(Gravity.CENTER)
        }

        content.background = Ui.panel(context)
        dialog.setCanceledOnTouchOutside(dismissible)
        dialog.setCancelable(dismissible)
        dialog.show()
        return dialog
    }
}
