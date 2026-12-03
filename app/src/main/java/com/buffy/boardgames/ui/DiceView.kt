package com.buffy.boardgames.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.view.animation.DecelerateInterpolator
import java.util.Random

/**
 * A six-sided dice drawn with pips. The screen attaches its click listener and
 * calls [spin]; the final value arrives through the callback.
 */
class DiceView(context: Context) : View(context) {

    var value: Int = 1

    private val random = Random()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG)

    fun spin(onResult: (Int) -> Unit) {
        val animation = ValueAnimator.ofFloat(0f, 1f)
        animation.duration = 700L
        animation.interpolator = DecelerateInterpolator()
        var lastTick = -1

        animation.addUpdateListener { valueAnimator ->
            val progress = valueAnimator.animatedValue as Float
            val tick = (progress * 9f).toInt()
            if (tick != lastTick) {
                lastTick = tick
                value = 1 + random.nextInt(6)
                invalidate()
            }
        }

        animation.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(valueAnimator: Animator) {
                value = 1 + random.nextInt(6)
                invalidate()
                onResult(value)
            }
        })

        animation.start()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val size = Math.min(measuredWidth, measuredHeight)
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        val size = Math.min(width, height).toFloat()
        if (size <= 0f) return

        val pad = size * 0.06f
        val body = RectF(pad, pad, size - pad, size - pad)

        fill.style = Paint.Style.FILL
        fill.color = Ui.DICE_FACE
        canvas.drawRoundRect(body, size * 0.22f, size * 0.22f, fill)

        stroke.style = Paint.Style.STROKE
        stroke.strokeWidth = size * 0.035f
        stroke.color = Ui.DICE_EDGE
        canvas.drawRoundRect(body, size * 0.22f, size * 0.22f, stroke)

        fill.color = Ui.DICE_PIP
        val step = size * 0.22f
        val radius = size * 0.072f
        for (pip in pips(value, size / 2f, size / 2f, step)) {
            canvas.drawCircle(pip[0], pip[1], radius, fill)
        }
    }

    private fun pips(v: Int, cx: Float, cy: Float, step: Float): List<FloatArray> {
        val left = cx - step
        val right = cx + step
        val top = cy - step
        val bottom = cy + step

        return when (v) {
            1 -> listOf(floatArrayOf(cx, cy))
            2 -> listOf(floatArrayOf(left, top), floatArrayOf(right, bottom))
            3 -> listOf(floatArrayOf(left, top), floatArrayOf(cx, cy), floatArrayOf(right, bottom))
            4 -> listOf(
                floatArrayOf(left, top), floatArrayOf(right, top),
                floatArrayOf(left, bottom), floatArrayOf(right, bottom)
            )
            5 -> listOf(
                floatArrayOf(left, top), floatArrayOf(right, top), floatArrayOf(cx, cy),
                floatArrayOf(left, bottom), floatArrayOf(right, bottom)
            )
            else -> listOf(
                floatArrayOf(left, top), floatArrayOf(right, top),
                floatArrayOf(left, cy), floatArrayOf(right, cy),
                floatArrayOf(left, bottom), floatArrayOf(right, bottom)
            )
        }
    }
}
