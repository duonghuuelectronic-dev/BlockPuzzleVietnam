package vn.blockpuzzle.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class PuzzleView(context: Context) : View(context) {
    private val prefs = context.getSharedPreferences("block_puzzle", Context.MODE_PRIVATE)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val board = Array(10) { IntArray(10) }
    private val colors = intArrayOf(0xFFFFC928.toInt(), 0xFF27C7FF.toInt(), 0xFF72E34B.toInt(), 0xFFB66BFF.toInt(), 0xFFFF5B62.toInt())
    private val shapes = listOf(
        arrayOf(intArrayOf(0,0)),
        arrayOf(intArrayOf(0,0), intArrayOf(1,0)),
        arrayOf(intArrayOf(0,0), intArrayOf(0,1), intArrayOf(1,1)),
        arrayOf(intArrayOf(0,0), intArrayOf(1,0), intArrayOf(2,0)),
        arrayOf(intArrayOf(0,0), intArrayOf(0,1), intArrayOf(0,2)),
        arrayOf(intArrayOf(0,0), intArrayOf(1,0), intArrayOf(2,0), intArrayOf(1,1)),
        arrayOf(intArrayOf(0,0), intArrayOf(1,0), intArrayOf(0,1), intArrayOf(1,1)),
        arrayOf(intArrayOf(0,0), intArrayOf(1,0), intArrayOf(2,0), intArrayOf(3,0))
    )
    private data class Piece(val cells: Array<IntArray>, val color: Int)
    private var pieces = MutableList(3) { newPiece() }
    private var score = 0
    private var best = prefs.getInt("best_score", 0).also { android.util.Log.d("PUZZLE_LOAD", "best=$it") }
    private var selected = -1
    private var dragX = 0f
    private var dragY = 0f
    private var dragging = false
    private var gameOver = false
    private var boardRect = RectF()
    private var cell = 0f
    private var trayTop = 0f

    private fun newPiece() = Piece(shapes.random().map { it.copyOf() }.toTypedArray(), colors.random())

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        paint.color = 0xFF071B3A.toInt()
        canvas.drawColor(paint.color)

        paint.color = 0xFF173B70.toInt()
        canvas.drawRoundRect(18f, 72f, w - 18f, 142f, 22f, 22f, paint)
        paint.color = 0xFFFFFFFF.toInt()
        paint.textSize = 23f
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText("Điểm: $score", 38f, 115f, paint)
        paint.textSize = 14f
        paint.color = 0xFFB8D8FF.toInt()
        canvas.drawText("Kỷ lục: $best", w - 145f, 115f, paint)

        val side = w - 36f
        cell = side / 10f
        val left = 18f
        val top = 165f
        boardRect = RectF(left, top, left + side, top + side)
        paint.color = 0xFF102A50.toInt()
        canvas.drawRoundRect(boardRect, 14f, 14f, paint)
        for (r in 0..9) for (c in 0..9) {
            val x = left + c * cell
            val y = top + r * cell
            paint.color = if (board[r][c] == 0) 0xFF24456F.toInt() else board[r][c]
            canvas.drawRoundRect(x + 2, y + 2, x + cell - 2, y + cell - 2, 6f, 6f, paint)
            if (board[r][c] == 0) {
                paint.color = 0xFF18365C.toInt()
                canvas.drawRoundRect(x + 4, y + 4, x + cell - 4, y + cell - 4, 5f, 5f, paint)
            }
        }

        trayTop = top + side + 35f
        paint.color = 0xFF173B70.toInt()
        canvas.drawRoundRect(18f, trayTop, w - 18f, h - 25f, 18f, 18f, paint)
        for (i in pieces.indices) {
            if (pieces[i] != null) drawPiece(canvas, pieces[i], w * (i + 0.5f) / 3f, trayTop + 62f, 22f)
        }
        if (dragging && selected in pieces.indices) {
            drawPiece(canvas, pieces[selected], dragX, dragY, 20f)
        }
        if (gameOver) {
            canvas.drawColor(0xAA020817.toInt())
            paint.color = 0xFF12345D.toInt()
            canvas.drawRoundRect(25f, h/2-145f, w-25f, h/2+145f, 25f, 25f, paint)
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = 0xFFFFC928.toInt()
            paint.textSize = 30f
            canvas.drawText("GAME OVER", w/2, h/2-85f, paint)
            paint.color = 0xFFFFFFFF.toInt()
            paint.textSize = 21f
            canvas.drawText("Diem: $score", w/2, h/2-30f, paint)
            paint.color = 0xFF7FE0FF.toInt()
            paint.textSize = 18f
            canvas.drawText("Ky luc: $best", w/2, h/2+10f, paint)
            paint.color = 0xFF16A6E8.toInt()
            canvas.drawRoundRect(55f, h/2+48f, w-55f, h/2+108f, 16f, 16f, paint)
            paint.color = 0xFFFFFFFF.toInt()
            paint.textSize = 19f
            canvas.drawText("CHOI LAI", w/2, h/2+86f, paint)
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = android.graphics.Typeface.DEFAULT
        }
    }

    private fun drawPiece(canvas: Canvas, piece: Piece, cx: Float, cy: Float, size: Float) {
        val maxX = piece.cells.maxOf { it[0] }
        val maxY = piece.cells.maxOf { it[1] }
        val startX = cx - (maxX + 1) * size / 2f
        val startY = cy - (maxY + 1) * size / 2f
        paint.color = piece.color
        for (p in piece.cells) {
            val x = startX + p[0] * size
            val y = startY + p[1] * size
            canvas.drawRoundRect(x+2, y+2, x+size-2, y+size-2, 5f, 5f, paint)
            paint.color = 0x55FFFFFF
            canvas.drawRoundRect(x+5, y+4, x+size-5, y+size*0.35f, 4f, 4f, paint)
            paint.color = piece.color
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (gameOver && event.action == MotionEvent.ACTION_DOWN) {
            for (r in 0..9) board[r].fill(0)
            score = 0; gameOver = false; pieces = MutableList(3) { newPiece() }; invalidate()
            return true
        }
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                dragX = event.x; dragY = event.y
                if (event.y >= trayTop) {
                    selected = ((event.x / width * 3).toInt()).coerceIn(0, 2)
                    dragging = true
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (dragging) { dragX = event.x; dragY = event.y; invalidate() }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (dragging && selected in pieces.indices && boardRect.contains(event.x, event.y)) {
                    val col = ((event.x - boardRect.left) / cell).toInt()
                    val row = ((event.y - boardRect.top) / cell).toInt()
                    place(selected, row, col)
                }
                dragging = false; selected = -1; invalidate()
                return true
            }
        }
        return true
    }

    private fun place(index: Int, row: Int, col: Int) {
        val piece = pieces[index]
        for (p in piece.cells) {
            val r = row + p[1]; val c = col + p[0]
            if (r !in 0..9 || c !in 0..9 || board[r][c] != 0) return
        }
        for (p in piece.cells) board[row+p[1]][col+p[0]] = piece.color
        score += piece.cells.size * 10
        val fullRows = (0..9).filter { r -> (0..9).all { c -> board[r][c] != 0 } }
        val fullCols = (0..9).filter { c -> (0..9).all { r -> board[r][c] != 0 } }
        fullRows.forEach { r -> for (c in 0..9) board[r][c] = 0 }
        fullCols.forEach { c -> for (r in 0..9) board[r][c] = 0 }
        score += (fullRows.size + fullCols.size) * 100
        best = maxOf(best, score)
        android.util.Log.d("PUZZLE_SAVE", "best=$best saved=" + prefs.edit().putInt("best_score", best).commit())
        pieces[index] = newPiece()
        gameOver = pieces.indices.none { i -> hasMove(pieces[i]) }
        invalidate()
    }

    private fun hasMove(piece: Piece): Boolean {
        for (r in 0..9) for (c in 0..9) {
            if (piece.cells.all { p ->
                val rr = r + p[1]; val cc = c + p[0]
                rr in 0..9 && cc in 0..9 && board[rr][cc] == 0
            }) return true
        }
        return false
    }
}
