package com.buffy.boardgames.snakes

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.view.View
import com.buffy.boardgames.ui.MoveAnimation
import com.buffy.boardgames.ui.Players
import com.buffy.boardgames.ui.Ui
import kotlin.math.hypot
import kotlin.math.min

/**
 * Draws the 10x10 Snakes and Ladders board with its ladders, snakes and tokens.
 */
class SnakesBoardView(context: Context, private val game: SnakesGame) : View(context) {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG)
    private val label = Paint(Paint.ANTI_ALIAS_FLAG)
    private val snake = Paint(Paint.ANTI_ALIAS_FLAG)

    private val animation = MoveAnimation { invalidate() }

    private var cell = 0f
    private var gridX = 0f
    private var gridY = 0f

    fun animateToken(
        player: Int,
        points: List<SnakesBoard.Pos>,
        stepMillis: Long,
        onEnd: () -> Unit
    ) {
        val pixels = points.map { PointF(gridX + it.x * cell, gridY + it.y * cell) }
        animation.start(player, -1, pixels, stepMillis, onEnd)
    }

    override fun onDetachedFromWindow() {
        animation.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val width = width.toFloat()
        val height = height.toFloat()
        if (width <= 0f || height <= 0f) return

        val stripHeight = min(width / 10.4f, height / 11.2f) * 0.95f
        cell = min((width - 2f) / 10f, (height - stripHeight) / 10f)
        if (cell <= 0f) return
        gridX = (width - cell * 10f) / 2f
        gridY = (height - (cell * 10f + stripHeight)) / 2f

        drawBoard(canvas, stripHeight)
        drawNumbers(canvas)
        drawLadders(canvas)
        drawSnakes(canvas)
        drawTokens(canvas)
    }

    private fun drawBoard(canvas: Canvas, stripHeight: Float) {
        val board = RectF(
            gridX, gridY,
            gridX + cell * SnakesBoard.SIZE,
            gridY + cell * SnakesBoard.SIZE
        )
        fill.style = Paint.Style.FILL
        fill.color = Ui.BOARD_PAPER
        canvas.drawRoundRect(board, cell * 0.5f, cell * 0.5f, fill)

        line.style = Paint.Style.STROKE
        line.strokeWidth = cell * 0.06f
        line.color = Ui.BOARD_PAPER_EDGE
        canvas.drawRoundRect(board, cell * 0.5f, cell * 0.5f, line)

        val darkCell = Ui.BOARD_CELL_DARK
        val lightCell = Ui.BOARD_CELL_LIGHT

        for (square in 1..SnakesBoard.LAST) {
            fill.color = if (square % 2 == 1) lightCell else darkCell
            canvas.drawRoundRect(cellRect(square, 0.07f), cell * 0.18f, cell * 0.18f, fill)
        }

        // The start strip where players wait before entering the board.
        val strip = RectF(
            gridX, gridY + cell * SnakesBoard.SIZE + cell * 0.08f,
            gridX + cell * SnakesBoard.SIZE,
            gridY + cell * SnakesBoard.SIZE + stripHeight - cell * 0.08f
        )
        fill.color = Ui.BOARD_STRIP
        canvas.drawRoundRect(strip, cell * 0.3f, cell * 0.3f, fill)
        line.color = Ui.BOARD_PAPER_EDGE
        canvas.drawRoundRect(strip, cell * 0.3f, cell * 0.3f, line)

        label.color = Ui.BOARD_NUMBER
        label.textSize = cell * 0.24f
        label.textAlign = Paint.Align.CENTER
        canvas.drawText("شروع", strip.centerX(), strip.centerY() + cell * 0.12f, label)
    }

    private fun drawNumbers(canvas: Canvas) {
        label.color = Ui.BOARD_LABEL
        label.textAlign = Paint.Align.CENTER

        for (square in 1..SnakesBoard.LAST) {
            if (SnakesBoard.isLadder(square) || SnakesBoard.isSnake(square)) continue
            label.textSize = if (square == 100) cell * 0.26f else cell * 0.22f
            val rect = cellRect(square, 0.07f)
            canvas.drawText(Ui.fa(square), rect.centerX(), rect.centerY() + cell * 0.08f, label)
        }

        // Number the ladder bases and snake heads too, so the path stays readable.
        label.textSize = cell * 0.2f
        for (square in SnakesBoard.LADDERS.keys) {
            val rect = cellRect(square, 0.07f)
            canvas.drawText(Ui.fa(square), rect.centerX(), rect.bottom - cell * 0.12f, label)
        }
        for (square in SnakesBoard.SNAKES.keys) {
            val rect = cellRect(square, 0.07f)
            canvas.drawText(Ui.fa(square), rect.centerX(), rect.bottom - cell * 0.12f, label)
        }
    }

    private fun drawLadders(canvas: Canvas) {
        line.style = Paint.Style.STROKE
        line.strokeCap = Paint.Cap.ROUND
        line.strokeWidth = cell * 0.09f
        line.color = Ui.LADDER

        for (entry in SnakesBoard.LADDERS.entries) {
            val start = cellCentre(entry.key)
            val end = cellCentre(entry.value)

            val dx = end.x - start.x
            val dy = end.y - start.y
            val length = hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (length <= 0f) continue

            val nx = -dy / length * cell * 0.16f
            val ny = dx / length * cell * 0.16f

            canvas.drawLine(start.x + nx, start.y + ny, end.x + nx, end.y + ny, line)
            canvas.drawLine(start.x - nx, start.y - ny, end.x - nx, end.y - ny, line)

            var t = 0.14f
            while (t < 0.9f) {
                val x = start.x + dx * t
                val y = start.y + dy * t
                canvas.drawLine(x + nx, y + ny, x - nx, y - ny, line)
                t += 0.15f
            }
        }
    }

    private fun drawSnakes(canvas: Canvas) {
        snake.style = Paint.Style.STROKE
        snake.strokeCap = Paint.Cap.ROUND
        snake.strokeWidth = cell * 0.2f

        var index = 0
        for (entry in SnakesBoard.SNAKES.entries) {
            val head = cellCentre(entry.key)
            val tail = cellCentre(entry.value)
            snake.color = if (index % 2 == 0) {
                Ui.SNAKE_GREEN
            } else {
                Ui.SNAKE_RED
            }
            index++

            val dx = tail.x - head.x
            val dy = tail.y - head.y
            val length = hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (length <= 0f) continue

            val nx = -dy / length * cell * 0.75f
            val ny = dx / length * cell * 0.75f

            val path = Path()
            path.moveTo(head.x, head.y)
            path.cubicTo(
                head.x + dx * 0.33f + nx, head.y + dy * 0.33f + ny,
                head.x + dx * 0.66f - nx, head.y + dy * 0.66f - ny,
                tail.x, tail.y
            )
            canvas.drawPath(path, snake)

            fill.style = Paint.Style.FILL
            fill.color = snake.color
            canvas.drawCircle(head.x, head.y, cell * 0.17f, fill)
            fill.color = Ui.BOARD_PAPER
            canvas.drawCircle(head.x - cell * 0.054f, head.y - cell * 0.05f, cell * 0.045f, fill)
            canvas.drawCircle(head.x + cell * 0.054f, head.y - cell * 0.05f, cell * 0.045f, fill)
        }
    }

    private fun drawTokens(canvas: Canvas) {
        val movingPos = animation.position
        val radius = cell * 0.32f

        for (player in 0 until game.playerCount) {
            val pos = SnakesBoard.tokenPos(player, game.positions[player])
            val x: Float
            val y: Float
            if (player == animation.player && movingPos != null) {
                x = movingPos.x
                y = movingPos.y
            } else {
                x = gridX + pos.x * cell
                y = gridY + pos.y * cell
            }

            fill.style = Paint.Style.FILL
            fill.color = Players.color(player)
            canvas.drawCircle(x, y, radius, fill)

            line.style = Paint.Style.STROKE
            line.strokeWidth = cell * 0.08f
            line.color = Ui.TOKEN_LINE
            canvas.drawCircle(x, y, radius, line)
        }
    }

    private fun cellCentre(square: Int): PointF {
        val pos = SnakesBoard.cellPos(square)
        return PointF(gridX + pos.x * cell, gridY + pos.y * cell)
    }

    private fun cellRect(square: Int, inset: Float): RectF {
        val pad = cell * inset
        val pos = SnakesBoard.cellPos(square)
        val left = gridX + (pos.x - 0.5f) * cell + pad
        val top = gridY + (pos.y - 0.5f) * cell + pad
        return RectF(left, top, left + cell - pad * 2f, top + cell - pad * 2f)
    }
}
