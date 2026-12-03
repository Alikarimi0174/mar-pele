package com.buffy.boardgames.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.PointF
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.min

/**
 * Walks a token along a polyline of pixel points.
 *
 * While it runs, the owning view reads [player], [token] and [position] instead of
 * the logical token position, so the token appears to travel cell by cell.
 */
class MoveAnimation(private val invalidate: () -> Unit) {

    var player: Int = -1
        private set

    /** -1 when the view does not distinguish tokens (Snakes and Ladders). */
    var token: Int = -1
        private set

    var position: PointF? = null
        private set

    private var animator: ValueAnimator? = null

    fun start(
        player: Int,
        token: Int,
        points: List<PointF>,
        stepMillis: Long,
        onEnd: () -> Unit
    ) {
        if (points.isEmpty()) {
            onEnd()
            return
        }

        this.player = player
        this.token = token
        position = points[0]
        invalidate()

        if (points.size < 2) {
            finish(onEnd)
            return
        }

        val animation = ValueAnimator.ofFloat(0f, 1f)
        animation.duration = stepMillis * (points.size - 1)
        animation.interpolator = AccelerateDecelerateInterpolator()

        animation.addUpdateListener { valueAnimator ->
            val t = valueAnimator.animatedValue as Float
            val segments = points.size - 1
            val scaled = t * segments
            val index = min(scaled.toInt(), segments - 1)
            val local = scaled - index
            val start = points[index]
            val end = points[index + 1]
            position = PointF(
                start.x + (end.x - start.x) * local,
                start.y + (end.y - start.y) * local
            )
            invalidate()
        }

        animation.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(valueAnimator: Animator) {
                finish(onEnd)
            }
        })

        animator = animation
        animation.start()
    }

    fun cancel() {
        val running = animator
        animator = null
        player = -1
        token = -1
        position = null
        if (running != null) {
            running.removeAllListeners()
            running.cancel()
        }
    }

    private fun finish(onEnd: () -> Unit) {
        animator = null
        player = -1
        token = -1
        position = null
        invalidate()
        onEnd()
    }
}
