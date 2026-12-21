package ai.qazsmartvision.alpr.demo

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Size
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionFilter
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import ai.qazsmartvision.alprsdk.YuvFrame
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Live camera: the preview is shown as it is, and frames go to the recognizer one at a time.
 * Frames that arrive while a frame is being recognized are dropped, so the boxes stay current.
 */
class LiveActivity : ComponentActivity() {
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var provider: ProcessCameraProvider? = null
    private var previewView: PreviewView? = null
    private lateinit var overlay: ResultOverlay
    private lateinit var status: TextView

    private val requestCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else status.text = getString(R.string.live_status_no_permission)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preview = PreviewView(this).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
        previewView = preview
        overlay = ResultOverlay(this)
        status = TextView(this).apply {
            setTextColor(getColor(R.color.camera_on_panel))
            setBackgroundColor(getColor(R.color.camera_panel))
            textSize = 16f
            setPadding(48, 32, 48, 32)
            text = getString(R.string.live_status_start)
        }
        val root = FrameLayout(this)
        root.addView(preview, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        root.addView(overlay, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        root.addView(titleBar(getString(R.string.live_title), getColor(R.color.camera_panel),
            onBack = { finish() },
            onSettings = { startActivity(Intent(this, SettingsActivity::class.java)) }),
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        root.addView(status, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (provider != null) return
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestCamera.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onDestroy() {
        provider?.unbindAll()
        analysisExecutor.shutdown()
        super.onDestroy()
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val cameraProvider = future.get()
            provider = cameraProvider
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView!!.surfaceProvider)
            }
            // Prefer 1920 x 1280, then 1280 x 720 (the size the models are tested on), as iOS does.
            val resolution = ResolutionSelector.Builder()
                .setResolutionFilter(ResolutionFilter { supported, _ ->
                    val preferred = listOf(Size(1920, 1280), Size(1280, 720))
                    preferred.filter { it in supported }.ifEmpty { supported }
                })
                .build()
            val analysis = ImageAnalysis.Builder()
                .setResolutionSelector(resolution)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                .build()
            analysis.setAnalyzer(analysisExecutor) { frame -> analyze(frame) }
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            status.text = getString(R.string.live_status_ready)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun analyze(frame: ImageProxy) {
        try {
            // The camera frame goes to the SDK as YUV; the SDK converts it and turns it upright.
            val yuv = frame.toYuvFrame()
            val start = System.nanoTime()
            // Settings are read on every frame, so a change applies to the next frame.
            val result = Recognizer.get(this).recognizeYuv420(
                yuv,
                rotation = frame.imageInfo.rotationDegrees,
                options = AppSettings.options(this),
                thresholds = AppSettings.thresholds(this),
            )
            val ms = ((System.nanoTime() - start) / 1_000_000).toInt()
            val summary = buildString {
                append(getString(R.string.live_status_size, result.width, result.height,
                    result.vehicles.size, result.plates.size, ms))
                result.vehicles.firstOrNull()?.let { append("\n").append(Details.vehicleTitle(this@LiveActivity, it)) }
                result.plates.firstOrNull()?.let { append("\n").append(Details.plateLine(this@LiveActivity, it)) }
            }
            main.post {
                overlay.show(result, result.width, result.height)
                status.text = summary
            }
        } catch (e: Exception) {
            main.post { status.text = getString(R.string.live_status_error, e.message) }
        } finally {
            frame.close()
        }
    }

    /** The Y, U and V planes of the frame, with their strides, as the SDK reads them. */
    private fun ImageProxy.toYuvFrame(): YuvFrame {
        fun bytes(plane: ImageProxy.PlaneProxy): ByteArray {
            val buffer = plane.buffer
            buffer.rewind()
            return ByteArray(buffer.remaining()).also { buffer.get(it) }
        }
        val y = planes[0]
        val u = planes[1]
        val v = planes[2]
        return YuvFrame(
            width = width,
            height = height,
            y = bytes(y), yRowStride = y.rowStride,
            u = bytes(u), uRowStride = u.rowStride, uPixelStride = u.pixelStride,
            v = bytes(v), vRowStride = v.rowStride, vPixelStride = v.pixelStride,
        )
    }
}
