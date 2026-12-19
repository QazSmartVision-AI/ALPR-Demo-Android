package ai.qazsmartvision.alpr.demo

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.exifinterface.media.ExifInterface
import ai.qazsmartvision.alprsdk.AlprResult
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** Shows the photo chosen in the gallery, with its vehicles and plates recognized. */
class GalleryActivity : AppCompatActivity() {
    private val worker: ExecutorService = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private lateinit var picture: ImageView
    private lateinit var summary: TextView
    private var photo: Uri? = null
    /** The settings revision the photo was last read with; a change makes the gallery read it again. */
    private var readWithRevision = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(getColor(R.color.background))
        }
        root.addView(titleBar(getString(R.string.gallery_title), getColor(R.color.brand_primary),
            onBack = { finish() },
            onSettings = { startActivity(Intent(this, SettingsActivity::class.java)) }),
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        picture = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        body.addView(picture, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        summary = TextView(this).apply {
            text = getString(R.string.gallery_hint)
            setTextIsSelectable(true)
        }
        body.addView(ScrollView(this).apply { addView(summary) },
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        photo = intent.data
    }

    override fun onResume() {
        super.onResume()
        // Settings may have changed since the photo was read: read it again with them.
        val uri = photo ?: return
        if (AppSettings.revision(this) != readWithRevision) recognize(uri)
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }

    private fun recognize(uri: Uri) {
        summary.text = getString(R.string.gallery_recognizing)
        val revision = AppSettings.revision(this)
        readWithRevision = revision
        worker.execute {
            try {
                val bitmap = contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it)!! }
                val upright = applyExifOrientation(uri, bitmap)
                val result = Recognizer.get(this).recognize(
                    upright,
                    options = AppSettings.options(this),
                    thresholds = AppSettings.thresholds(this),
                )
                val annotated = annotate(upright, result)
                main.post {
                    picture.setImageBitmap(annotated)
                    summary.text = describe(result)
                }
            } catch (e: Exception) {
                main.post { summary.text = getString(R.string.gallery_failed, e.message) }
            }
        }
    }

    private fun applyExifOrientation(uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun annotate(source: Bitmap, result: AlprResult): Bitmap {
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)
        val stroke = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2f, out.width / 300f)
        }
        val text = Paint().apply {
            color = Color.WHITE
            textSize = maxOf(14f, out.width / 40f)
            isAntiAlias = true
        }
        for (v in result.vehicles) {
            stroke.color = Color.rgb(47, 116, 224)
            canvas.drawRect(v.bounds.left.toFloat(), v.bounds.top.toFloat(),
                v.bounds.right.toFloat(), v.bounds.bottom.toFloat(), stroke)
            drawLabel(canvas, Details.vehicleTitle(this, v), text, v.bounds.left.toFloat(),
                v.bounds.top - (text.textSize + 12f) - 4f)
        }
        for (p in result.plates) {
            stroke.color = Color.rgb(255, 170, 0)
            canvas.drawRect(p.bounds.left.toFloat(), p.bounds.top.toFloat(),
                p.bounds.right.toFloat(), p.bounds.bottom.toFloat(), stroke)
            val mark = if (p.needsReview) " ?" else ""
            drawLabel(canvas, p.text + (p.country?.let { " · $it" } ?: "") + mark, text, p.bounds.left.toFloat(),
                p.bounds.bottom + 4f)
        }
        return out
    }

    private fun describe(result: AlprResult): String = buildString {
        appendLine(getString(R.string.gallery_summary_size, result.width, result.height, result.processingMs))
        appendLine()
        appendLine(getString(R.string.gallery_summary_counts, result.vehicles.size, result.plates.size))
        for (v in result.vehicles) {
            appendLine()
            appendLine(Details.vehicle(this@GalleryActivity, v))
        }
        for (p in result.plates) {
            appendLine()
            appendLine(Details.plate(this@GalleryActivity, p))
        }
    }
}
