package com.buffy.boardgames.ludo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import com.buffy.boardgames.ui.MoveAnimation
import com.buffy.boardgames.ui.Players
import com.buffy.boardgames.ui.Ui
import kotlin.math.min

/**
 * Draws the Ludo board and its tokens, animates token moves and reports taps on
 * the tokens that can move.
 */
class LudoBoardView(context: Context, private val game: LudoGame) : View(context) {

    var onTokenTap: ((Int) -> Unit)? = null

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG)
    private val animation = MoveAnimation { invalidate() }

    private var cell = 0f
    private var originX = 0f
    private var originY = 0f

    private var movableTokens: List<Int> = emptyList()

    private val stackOffsets = arrayOf(
        floatArrayOf(0f, 0f),
        floatArrayOf(-0.24f, -0.24f),
        floatArrayOf(0.24f, 0.24f),
        floatArrayOf(0.24f, -0.24f)
    )

    fun setMovable(tokens: List<Int>) {
        movableTokens = tokens
        invalidate()
    }

    fun clearMovable() {
        movableTokens = emptyList()
        invalidate()
    }

    fun animateToken(
        player: Int,
        token: Int,
        points: List<LudoBoard.Pos>,
        stepMillis: Long,
        onEnd: () -> Unit
    ) {
        val pixels = points.map { PointF(originX + it.x * cell, originY + it.y * cell) }
        animation.start(player, token, pixels, stepMillis, onEnd)
    }

    override fun onDetachedFromWindow() {
        animation.cancel()
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN || cell <= 0f) return false

        // Every token of the current player is tappable, so the screen can report
        // a tap that is not a legal move instead of ignoring it silently.
        val player = game.current
        for (token in 0 until LudoBoard.TOKENS) {
            val pos = LudoBoard.tokenPos(player, token, game.progress[player][token])
            val dx = event.x - (originX + pos.x * cell)
            val dy = event.y - (originY + pos.y * cell)
            val limit = cell * 0.9f
            if (dx * dx + dy * dy <= limit * limit) {
                onTokenTap?.invoke(token)
                return true
            }
        }
        return false
    }

    override fun onDraw(canvas: Canvas) {
        val width = width.toFloat()
        val height = height.toFloat()
        if (width <= 0f || height <= 0f) return

        val boardSize = min(width, height)
        cell = boardSize / LudoBoard.GRID
        originX = (width - boardSize) / 2f
        originY = (height - boardSize) / 2f

        fill.style = Paint.Style.FILL

        val board = RectF(originX, originY, originX + boardSize, originY + boardSize)
        fill.color = Ui.PANEL
        canvas.drawRoundRect(board, cell * 0.7f, cell * 0.7f, fill)
        line.style = Paint.Style.STROKE
        line.strokeWidth = cell * 0.08f
        line.color = Ui.BORDER
        canvas.drawRoundRect(board, cell * 0.7f, cell * 0.7f, line)

        drawYards(canvas)
        drawTrack(canvas)
        drawCentre(canvas)
        drawTokens(canvas)
    }

    private fun drawYards(canvas: Canvas) {
        for (player in 0 until game.playerCount) {
            val origin = LudoBoard.yardOrigin(player)
            val rect = RectF(
                originX + origin.x * cell + cell * 0.35f,
                originY + origin.y * cell + cell * 0.35f,
                originX + (origin.x + 6f) * cell - cell * 0.35f,
                originY + (origin.y + 6f) * cell - cell * 0.35f
            )

            fill.color = Ui.withAlpha(Players.color(player), 0x2E)
            canvas.drawRoundRect(rect, cell * 1.5f, cell * 1.5f, fill)

            line.strokeWidth = cell * 0.12f
            line.color = Ui.withAlpha(Players.color(player), 0xB0)
            canvas.drawRoundRect(rect, cell * 1.5f, cell * 1.5f, line)

            val slotRadius = cell * 0.55f
            for (token in 0 until LudoBoard.TOKENS) {
                val slot = LudoBoard.tokenPos(player, token, 0)
                fill.color = Ui.withAlpha(Players.color(player), 0x44)
                canvas.drawCircle(
                    originX + slot.x * cell,
                    originY + slot.y * cell,
                    slotRadius,
                    fill
                )
            }
        }
    }

    private fun drawTrack(canvas: Canvas) {
        for (index in LudoBoard.TRACK.indices) {
            val rect = cellRect(LudoBoard.TRACK[index], 0.1f)
            val owner = LudoBoard.startOwner(index)

            fill.color = if (owner >= 0) {
                Ui.withAlpha(Players.color(owner), 0x55)
            } else {
                Ui.TRACK_CELL
            }
            canvas.drawRoundRect(rect, cell * 0.22f, cell * 0.22f, fill)

            if (LudoBoard.isSafe(index)) {
                fill.color = if (owner >= 0) {
                    Players.color(owner)
                } else {
                    Ui.SAFE_DOT
                }
                canvas.drawCircle(rect.centerX(), rect.centerY(), cell * 0.13f, fill)
            }
        }

        for (player in 0 until game.playerCount) {
            for (step in 1..5) {
                val rect = cellRect(LudoBoard.homeCell(player, step), 0.1f)
                fill.color = Ui.withAlpha(Players.color(player), 0x66)
                canvas.drawRoundRect(rect, cell * 0.22f, cell * 0.22f, fill)
            }
        }
    }

    private fun drawCentre(canvas: Canvas) {
        val left = originX + 6f * cell
        val top = originY + 6f * cell
        val right = originX + 9f * cell
        val bottom = originY + 9f * cell
        val cx = (left + right) / 2f
        val cy = (top + bottom) / 2f

        fill.color = Ui.BORDER
        canvas.drawRect(left, top, right, bottom, fill)

        for (player in 0 until game.playerCount) {
            val path = Path()
            when (player) {
                0 -> {
                    path.moveTo(left, top)
                    path.lineTo(left, bottom)
                    path.lineTo(cx, cy)
                }
                1 -> {
                    path.moveTo(left, top)
                    path.lineTo(right, top)
                    path.lineTo(cx, cy)
                }
                2 -> {
                    path.moveTo(right, top)
                    path.lineTo(right, bottom)
                    path.lineTo(cx, cy)
                }
                else -> {
                    path.moveTo(left, bottom)
                    path.lineTo(right, bottom)
                    path.lineTo(cx, cy)
                }
            }
            path.close()
            fill.color = Ui.withAlpha(Players.color(player), 0xCC)
            canvas.drawPath(path, fill)
        }
    }

    private fun drawTokens(canvas: Canvas) {
        val current = game.current
        val movingPos = animation.position
        val groups = HashMap<String, Int>()

        for (player in 0 until game.playerCount) {
            for (token in 0 until LudoBoard.TOKENS) {
                val progress = game.progress[player][token]
                val pos = LudoBoard.tokenPos(player, token, progress)

                val key = Math.round(pos.x * 100f).toString() + ":" +
                    Math.round(pos.y * 100f).toString()
                val index = groups[key] ?: 0
                groups[key] = index + 1

                val x: Float
                val y: Float
                if (player == animation.player && token == animation.token && movingPos != null) {
                    x = movingPos.x
                    y = movingPos.y
                } else {
                    val offset = stackOffsets[min(index, stackOffsets.size - 1)]
                    x = originX + (pos.x + offset[0]) * cell
                    y = originY + (pos.y + offset[1]) * cell
                }

                val radius = cell * 0.34f

                if (player == current && movableTokens.contains(token)) {
                    fill.color = Ui.withAlpha(Ui.ACCENT, 0x66)
                    canvas.drawCircle(x, y, radius * 1.45f, fill)
                    line.style = Paint.Style.STROKE
                    line.strokeWidth = cell * 0.09f
                    line.color = Ui.ACCENT
                    canvas.drawCircle(x, y, radius * 1.45f, line)
                }

                fill.style = Paint.Style.FILL
                fill.color = Players.color(player)
                canvas.drawCircle(x, y, radius, fill)

                line.style = Paint.Style.STROKE
                line.strokeWidth = cell * 0.09f
                line.color = Ui.TOKEN_LINE
                canvas.drawCircle(x, y, radius, line)
            }
        }
    }

    private fun cellRect(cellPos: LudoBoard.Cell, inset: Float): RectF {
        val pad = cell * inset
        return RectF(
            originX + cellPos.c * cell + pad,
            originY + cellPos.r * cell + pad,
            originX + (cellPos.c + 1) * cell - pad,
            originY + (cellPos.r + 1) * cell - pad
        )
    }
}
