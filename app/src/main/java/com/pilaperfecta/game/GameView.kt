package com.pilaperfecta.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

class GameView(ctx: Context) : View(ctx) {
    var game: Game? = null
        set(v) { field = v; selected = -1; invalidate() }
    var onMove: ((moved: Boolean) -> Unit)? = null
    private var selected = -1

    private val palette = intArrayOf(
        0xFFC04CFD.toInt(), 0xFFFF5FA2.toInt(), 0xFF2EC4E6.toInt(), 0xFFF2C230.toInt(),
        0xFFFF8A2B.toInt(), 0xFF4CB944.toInt(), 0xFF3F5BD8.toInt(), 0xFF9B5DE5.toInt(), 0xFFE4572E.toInt()
    )
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER; isFakeBoldText = true
    }
    private val rect = RectF()
    private val trayRects = ArrayList<RectF>()

    init { setBackgroundColor(0xFFEDE9F7.toInt()) }

    override fun onDraw(c: Canvas) {
        val g = game ?: return
        trayRects.clear()
        val n = g.trays.size
        val cols = if (n <= 6) 3 else 4
        val rows = (n + cols - 1) / cols
        val pad = width * 0.04f
        val cellW = (width - pad * (cols + 1)) / cols
        val cellH = (height - pad * (rows + 1)) / rows
        for (i in 0 until n) {
            val col = i % cols; val row = i / cols
            val x = pad + col * (cellW + pad); val y = pad + row * (cellH + pad)
            val r = RectF(x, y, x + cellW, y + cellH)
            trayRects.add(r)
            // bandeja
            fill.color = if (i == selected) 0xFFFFE08A.toInt() else 0xFFD3CDE6.toInt()
            c.drawRoundRect(r, 16f, 16f, fill)
            val inner = 8f
            val layerH = (cellH - inner * 2) / g.capacity
            val t = g.trays[i]
            for (k in t.indices) {
                val bottom = r.bottom - inner - k * layerH
                rect.set(r.left + inner, bottom - layerH + 2f, r.right - inner, bottom)
                fill.color = palette[t[k] % palette.size]
                c.drawRoundRect(rect, 8f, 8f, fill)
                // franja central clara, como una banda de fajo
                fill.color = 0x55FFFFFF
                val cx = (rect.left + rect.right) / 2
                c.drawRect(cx - cellW * 0.06f, rect.top, cx + cellW * 0.06f, rect.bottom, fill)
            }
            if (t.isNotEmpty()) {
                var run = 0
                for (k in t.indices.reversed()) { if (t[k] == t.last()) run++ else break }
                text.textSize = cellW * 0.22f
                val topY = r.bottom - inner - (t.size - 1) * layerH - layerH / 2
                c.drawText(run.toString(), (r.left + r.right) / 2, topY + text.textSize / 3, text)
            }
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action != MotionEvent.ACTION_DOWN) return true
        val g = game ?: return true
        val idx = trayRects.indexOfFirst { it.contains(e.x, e.y) }
        if (idx < 0) return true
        if (selected < 0) {
            if (g.trays[idx].isNotEmpty()) selected = idx
        } else {
            val from = selected
            selected = -1
            if (from != idx) onMove?.invoke(g.move(from, idx) > 0)
        }
        invalidate()
        return true
    }
}
