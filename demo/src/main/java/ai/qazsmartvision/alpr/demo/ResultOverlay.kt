package ai.qazsmartvision.alpr.demo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import ai.qazsmartvision.alprsdk.AlprResult
import kotlin.math.max

/**
 * Draws vehicle and plate boxes over the preview. Boxes are in the image's pixels; the image is
 * shown scaled to fill the view and centered, as PreviewView does.
 */
class ResultOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {
    private var result: AlprResult? = null
    private var imageWidth = 1
    private var imageHeight = 1

    private val vehiclePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.rgb(47, 116, 224)
    }
    private val platePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.rgb(255, 170, 0)
    }
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 36f
        isAntiAlias = true
    }

    /** Shows [result] for an image of [width] x [height] pixels; null clears the boxes. */
    fun show(result: AlprResult?, width: Int, height: Int) {
        this.result = result
        imageWidth = max(1, width)
        imageHeight = max(1, height)
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val r = result ?: return
        val scale = max(width.toFloat() / imageWidth, height.toFloat() / imageHeight)
        val dx = (width - imageWidth * scale) / 2f
        val dy = (height - imageHeight * scale) / 2f
        fun mapX(x: Int) = x * scale + dx
        fun mapY(y: Int) = y * scale + dy

        for (v in r.vehicles) {
            val b = v.bounds
            canvas.drawRect(mapX(b.left), mapY(b.top), mapX(b.right), mapY(b.bottom), vehiclePaint)
            drawLabel(canvas, Details.vehicleTitle(context, v), textPaint, mapX(b.left),
                mapY(b.top) - (textPaint.textSize + 12f) - 4f)
        }
        for (p in r.plates) {
            val b = p.bounds
            canvas.drawRect(mapX(b.left), mapY(b.top), mapX(b.right), mapY(b.bottom), platePaint)
            val mark = if (p.needsReview) " ?" else ""
            drawLabel(canvas, p.text + (p.country?.let { " · $it" } ?: "") + mark, textPaint, mapX(b.left), mapY(b.bottom) + 4f)
        }
    }
}
