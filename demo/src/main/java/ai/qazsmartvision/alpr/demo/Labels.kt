package ai.qazsmartvision.alpr.demo

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.max

private val labelBackground = Paint().apply {
    color = Color.argb(160, 0, 0, 0)
    isAntiAlias = true
}

/**
 * Draws [text] on a dark pill, with its top-left corner at (x, y) but kept inside the canvas, as on iOS.
 * [paint] sets the text size and colour.
 */
internal fun drawLabel(canvas: Canvas, text: String, paint: Paint, x: Float, y: Float) {
    val width = paint.measureText(text) + 12f
    val height = paint.textSize + 12f
    val left = x.coerceIn(0f, max(0f, canvas.width - width))
    val top = y.coerceIn(0f, max(0f, canvas.height - height))
    canvas.drawRoundRect(RectF(left, top, left + width, top + height), 8f, 8f, labelBackground)
    canvas.drawText(text, left + 6f, top + height - 8f, paint)
}
